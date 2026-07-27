package com.riseup.backend.kafka.consumer;

import com.riseup.backend.kafka.event.*;
import com.riseup.backend.kafka.service.IdempotentConsumerService;
import com.riseup.backend.portfolio.service.PortfolioService;
import com.riseup.backend.saga.domain.SagaStep;
import com.riseup.backend.saga.repository.SagaStepRepository;
import com.riseup.backend.saga.service.OrderSagaManager;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.slf4j.Marker;
import org.slf4j.MarkerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@ConditionalOnProperty(name = "app.kafka.enabled", havingValue = "true")
@RequiredArgsConstructor
@Slf4j
public class PortfolioConsumer {

    private final PortfolioService portfolioService;
    private final OrderSagaManager sagaManager;
    private final SagaStepRepository sagaStepRepository;
    private final IdempotentConsumerService idempotencyService;

    private static final String STEP_PORTFOLIO = "PORTFOLIO_UPDATE";

    @KafkaListener(
            topics = "trade.events",
            groupId = "riseup-portfolio-saga-group",
            concurrency = "${spring.kafka.listener.concurrency:3}"
    )
    public void consume(ConsumerRecord<String, Object> record, Acknowledgment ack) {
        Object value = record.value();
        
        String eventId = (value instanceof BaseEvent) ? ((BaseEvent) value).getEventId() : "N/A";
        String traceId = org.slf4j.MDC.get("traceId");
        String correlationId = org.slf4j.MDC.get("correlationId");
        Marker businessMarker = MarkerFactory.getMarker("BUSINESS");
        log.info(businessMarker, "Kafka Consumer: Topic={}, Partition={}, Offset={}, Key={}, ConsumerGroup=\"riseup-portfolio-saga-group\", EventId={}, CorrelationId={}, TraceId={}",
                record.topic(), record.partition(), record.offset(), record.key(), eventId, correlationId, traceId);


        if (value instanceof TradeExecutedEvent event) {
            handleTradeExecuted(record, event);
        }

        ack.acknowledge();
    }

    private void handleTradeExecuted(ConsumerRecord<?, ?> record, TradeExecutedEvent event) {
        String sagaId = event.getCorrelationId();
        idempotencyService.setupMdcContext(record, event);
        try {
            if (idempotencyService.checkAndMarkProcessed(event.getEventId())) {
                return;
            }

            Optional<SagaStep> stepOpt = sagaStepRepository.findBySagaIdAndStepName(sagaId, STEP_PORTFOLIO);
            if (stepOpt.isPresent() && "COMPLETED".equals(stepOpt.get().getStatus())) {
                log.info("Step {} already completed for saga {}", STEP_PORTFOLIO, sagaId);
                return;
            }

            sagaManager.updateSagaState(sagaId, STEP_PORTFOLIO, "IN_PROGRESS");

            try {
                portfolioService.addHolding(
                        event.getUserId(),
                        event.getSymbol(),
                        event.getQuantity(),
                        event.getExecutionPrice()
                );

                sagaManager.updateSagaState(sagaId, STEP_PORTFOLIO, "COMPLETED");

                sagaManager.publishNextEvent(PortfolioUpdatedEvent.builder()
                        .sagaId(sagaId)
                        .correlationId(sagaId)
                        .userId(event.getUserId())
                        .orderId(event.getOrderId())
                        .orderReference(event.getOrderReference())
                        .symbol(event.getSymbol())
                        .quantity(event.getQuantity())
                        .eventType("portfolio.updated")
                        .build());
            } catch (Exception ex) {
                log.error("Portfolio update failed for saga {}", sagaId, ex);

                SagaStep step = sagaStepRepository.findBySagaIdAndStepName(sagaId, STEP_PORTFOLIO).orElse(null);
                int retries = (step != null) ? step.getRetries() : 0;

                if (retries < 3 && isRetryable(ex)) {
                    log.info("Retryable portfolio update failure. Retrying step {} for saga {}", STEP_PORTFOLIO, sagaId);
                    sagaManager.incrementSagaRetry(sagaId);
                    if (step != null) {
                        step.setRetries(retries + 1);
                        sagaStepRepository.save(step);
                    }
                    throw new RuntimeException("Retry portfolio update", ex);
                } else {
                    sagaManager.recordStepFailure(sagaId, STEP_PORTFOLIO, "Portfolio update failed: " + ex.getMessage(), ex.toString());

                    sagaManager.publishNextEvent(PortfolioUpdateFailedEvent.builder()
                            .sagaId(sagaId)
                            .correlationId(sagaId)
                            .userId(event.getUserId())
                            .orderId(event.getOrderId())
                            .orderReference(event.getOrderReference())
                            .symbol(event.getSymbol())
                            .quantity(event.getQuantity())
                            .reason(ex.getMessage())
                            .eventType("portfolio.update.failed")
                            .build());
                }
            }
        } finally {
            idempotencyService.clearMdcContext();
        }
    }

    private boolean isRetryable(Exception ex) {
        String msg = ex.getMessage();
        if (msg != null && msg.contains("not found")) {
            return false;
        }
        return true;
    }
}
