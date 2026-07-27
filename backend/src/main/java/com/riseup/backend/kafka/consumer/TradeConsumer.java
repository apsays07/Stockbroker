package com.riseup.backend.kafka.consumer;

import com.riseup.backend.kafka.event.*;
import com.riseup.backend.kafka.service.IdempotentConsumerService;
import com.riseup.backend.orders.domain.Order;
import com.riseup.backend.orders.repository.OrderRepository;
import com.riseup.backend.saga.domain.SagaStep;
import com.riseup.backend.saga.repository.SagaStepRepository;
import com.riseup.backend.saga.service.OrderSagaManager;
import com.riseup.backend.trades.service.TradeService;
import com.riseup.backend.core.constants.enums.TradeType;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.slf4j.Marker;
import org.slf4j.MarkerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.scheduling.TaskScheduler;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Optional;

@Service
@ConditionalOnProperty(name = "app.kafka.enabled", havingValue = "true")
@RequiredArgsConstructor
@Slf4j
public class TradeConsumer {

    private final TradeService tradeService;
    private final OrderRepository orderRepository;
    private final OrderSagaManager sagaManager;
    private final SagaStepRepository sagaStepRepository;
    private final IdempotentConsumerService idempotencyService;
    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final TaskScheduler taskScheduler;

    private static final String STEP_EXECUTE = "TRADE_EXECUTE";
    private static final String STEP_CANCEL = "TRADE_CANCEL";

    @KafkaListener(
            topics = {"wallet.events", "portfolio.events"},
            groupId = "riseup-trade-saga-group",
            concurrency = "${spring.kafka.listener.concurrency:3}"
    )
    public void consume(ConsumerRecord<String, Object> record, Acknowledgment ack) {
        Object value = record.value();
        
        String eventId = (value instanceof BaseEvent) ? ((BaseEvent) value).getEventId() : "N/A";
        String traceId = org.slf4j.MDC.get("traceId");
        String correlationId = org.slf4j.MDC.get("correlationId");
        Marker businessMarker = MarkerFactory.getMarker("BUSINESS");
        log.info(businessMarker, "Kafka Consumer: Topic={}, Partition={}, Offset={}, Key={}, ConsumerGroup=\"riseup-trade-saga-group\", EventId={}, CorrelationId={}, TraceId={}",
                record.topic(), record.partition(), record.offset(), record.key(), eventId, correlationId, traceId);


        if (value instanceof WalletReservedEvent event) {
            handleWalletReserved(record, event);
        } else if (value instanceof PortfolioUpdateFailedEvent event) {
            handleCompensation(record, event.getSagaId(), event.getOrderReference(), event);
        }

        ack.acknowledge();
    }

    private void handleWalletReserved(ConsumerRecord<?, ?> record, WalletReservedEvent event) {
        if (!event.isMatched()) {
            log.info("Saga {} is a limit order and has not been matched yet. Skipping trade execution.", event.getSagaId());
            return;
        }

        String sagaId = event.getCorrelationId();
        idempotencyService.setupMdcContext(record, event);
        try {
            if (idempotencyService.checkAndMarkProcessed(event.getEventId())) {
                return;
            }

            Optional<SagaStep> stepOpt = sagaStepRepository.findBySagaIdAndStepName(sagaId, STEP_EXECUTE);
            if (stepOpt.isPresent() && "COMPLETED".equals(stepOpt.get().getStatus())) {
                log.info("Step {} already completed for saga {}", STEP_EXECUTE, sagaId);
                return;
            }

            sagaManager.updateSagaState(sagaId, STEP_EXECUTE, "IN_PROGRESS");

            try {
                TradeType type = "BUY".equalsIgnoreCase(event.getDirection()) 
                        ? TradeType.BUY 
                        : TradeType.SELL;

                var tradeResponse = tradeService.executeTradeForOrder(
                        event.getUserId(),
                        event.getOrderId(),
                        event.getOrderReference(),
                        event.getSymbol(),
                        event.getQuantity(),
                        type
                );

                sagaManager.updateSagaState(sagaId, STEP_EXECUTE, "COMPLETED");

                sagaManager.publishNextEvent(TradeExecutedEvent.builder()
                        .sagaId(sagaId)
                        .correlationId(sagaId)
                        .userId(event.getUserId())
                        .orderId(event.getOrderId())
                        .orderReference(event.getOrderReference())
                        .symbol(event.getSymbol())
                        .quantity(event.getQuantity())
                        .executionPrice(tradeResponse.executionPrice())
                        .totalAmount(tradeResponse.totalAmount())
                        .tradeReference(tradeResponse.tradeReference())
                        .eventType("trade.executed")
                        .build());
            } catch (Exception ex) {
                log.error("Trade execution failed for saga {}", sagaId, ex);

                SagaStep step = sagaStepRepository.findBySagaIdAndStepName(sagaId, STEP_EXECUTE).orElse(null);
                int retries = (step != null) ? step.getRetries() : 0;

                if (retries < 3 && isRetryable(ex)) {
                    log.info("Retryable trade failure. Retrying step {} for saga {}", STEP_EXECUTE, sagaId);
                    sagaManager.incrementSagaRetry(sagaId);
                    if (step != null) {
                        step.setRetries(retries + 1);
                        sagaStepRepository.save(step);
                    }
                    throw new RuntimeException("Retry trade execution", ex);
                } else {
                    sagaManager.recordStepFailure(sagaId, STEP_EXECUTE, "Trade execution failed: " + ex.getMessage(), ex.toString());

                    sagaManager.publishNextEvent(TradeExecutionFailedEvent.builder()
                            .sagaId(sagaId)
                            .correlationId(sagaId)
                            .userId(event.getUserId())
                            .orderId(event.getOrderId())
                            .orderReference(event.getOrderReference())
                            .totalAmount(event.getAmount())
                            .reason(ex.getMessage())
                            .eventType("trade.execution.failed")
                            .build());
                }
            }
        } finally {
            idempotencyService.clearMdcContext();
        }
    }

    private void handleCompensation(ConsumerRecord<?, ?> record, String sagaId, String orderRef, PortfolioUpdateFailedEvent sourceEvent) {
        idempotencyService.setupMdcContext(record, sourceEvent);
        try {
            if (idempotencyService.checkAndMarkProcessed(sourceEvent.getEventId())) {
                return;
            }

            Optional<SagaStep> stepOpt = sagaStepRepository.findBySagaIdAndStepName(sagaId, STEP_CANCEL);
            if (stepOpt.isPresent() && "COMPLETED".equals(stepOpt.get().getStatus())) {
                log.info("Compensation step {} already completed for saga {}", STEP_CANCEL, sagaId);
                return;
            }

            sagaManager.updateSagaState(sagaId, STEP_CANCEL, "IN_PROGRESS");

            try {
                tradeService.cancelTradeForOrder(sourceEvent.getUserId(), sourceEvent.getOrderId());
                sagaManager.updateSagaState(sagaId, STEP_CANCEL, "COMPLETED");

                sagaManager.publishNextEvent(TradeExecutionFailedEvent.builder()
                        .sagaId(sagaId)
                        .correlationId(sagaId)
                        .userId(sourceEvent.getUserId())
                        .orderId(sourceEvent.getOrderId())
                        .orderReference(orderRef)
                        .reason("Portfolio update failed, trade compensated.")
                        .eventType("trade.execution.failed")
                        .build());
            } catch (Exception ex) {
                log.error("Failed to cancel trade on compensation for saga {}", sagaId, ex);
                sagaManager.recordStepFailure(sagaId, STEP_CANCEL, "Trade cancellation failed: " + ex.getMessage(), ex.toString());

                SagaStep step = sagaStepRepository.findBySagaIdAndStepName(sagaId, STEP_CANCEL).orElse(null);
                int currentRetries = (step != null) ? step.getRetries() : 0;

                if (currentRetries < 4) {
                    int nextRetry = currentRetries + 1;
                    if (step != null) {
                        step.setRetries(nextRetry);
                        sagaStepRepository.save(step);
                    }
                    int delaySeconds = getCompensationDelay(nextRetry);
                    log.info("Scheduling compensation retry #{} in {} seconds for saga {}", nextRetry, delaySeconds, sagaId);

                    taskScheduler.schedule(() -> {
                        log.info("Executing scheduled compensation retry #{} for saga {}", nextRetry, sagaId);
                        kafkaTemplate.send(record.topic(), record.key() != null ? record.key().toString() : sagaId, sourceEvent);
                    }, Instant.now().plusSeconds(delaySeconds));
                } else {
                    log.error("Compensation retries exhausted for saga {}. Routing to DLQ.", sagaId);
                    sagaManager.failCompensation(sagaId, "Compensation retries exhausted: " + ex.getMessage());
                    sagaManager.incrementDlqCounter();
                    
                    // Route to DLQ
                    kafkaTemplate.send("trade.compensation.dlq", sagaId, sourceEvent);
                }
            }
        } finally {
            idempotencyService.clearMdcContext();
        }
    }

    private boolean isRetryable(Exception ex) {
        String msg = ex.getMessage();
        if (msg != null && (msg.contains("Insufficient") || msg.contains("not found"))) {
            return false;
        }
        return true;
    }

    private int getCompensationDelay(int attempt) {
        switch (attempt) {
            case 1: return 5;
            case 2: return 15;
            case 3: return 30;
            case 4: return 60;
            default: return 0;
        }
    }
}
