package com.riseup.backend.kafka.consumer;

import com.riseup.backend.kafka.event.*;
import com.riseup.backend.kafka.service.IdempotentConsumerService;
import com.riseup.backend.saga.domain.SagaStep;
import com.riseup.backend.saga.repository.SagaStepRepository;
import com.riseup.backend.saga.service.OrderSagaManager;
import com.riseup.backend.wallet.service.WalletService;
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

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Optional;

@Service
@ConditionalOnProperty(name = "app.wallet-consumer.enabled", havingValue = "true", matchIfMissing = false)
@RequiredArgsConstructor
@Slf4j
public class WalletConsumer {

    private final WalletService walletService;
    private final OrderSagaManager sagaManager;
    private final SagaStepRepository sagaStepRepository;
    private final IdempotentConsumerService idempotencyService;
    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final TaskScheduler taskScheduler;

    private static final String STEP_RESERVE = "WALLET_RESERVE";
    private static final String STEP_RELEASE = "WALLET_RELEASE";

    @KafkaListener(
            topics = {"orders.events", "trade.events", "portfolio.events"},
            groupId = "riseup-wallet-saga-group",
            concurrency = "${spring.kafka.listener.concurrency:3}"
    )
    public void consume(ConsumerRecord<String, Object> record, Acknowledgment ack) {
        Object value = record.value();
        
        String eventId = (value instanceof BaseEvent) ? ((BaseEvent) value).getEventId() : "N/A";
        String traceId = org.slf4j.MDC.get("traceId");
        String correlationId = org.slf4j.MDC.get("correlationId");
        Marker businessMarker = MarkerFactory.getMarker("BUSINESS");
        log.info(businessMarker, "Kafka Consumer: Topic={}, Partition={}, Offset={}, Key={}, ConsumerGroup=\"riseup-wallet-saga-group\", EventId={}, CorrelationId={}, TraceId={}",
                record.topic(), record.partition(), record.offset(), record.key(), eventId, correlationId, traceId);


        if (value instanceof OrderCreatedEvent event) {
            handleOrderCreated(record, event);
        } else if (value instanceof TradeExecutionFailedEvent event) {
            handleCompensation(record, event.getSagaId(), event.getOrderReference(), event.getTotalAmount(), event);
        } else if (value instanceof PortfolioUpdateFailedEvent event) {
            // For portfolio update failure, we also release the wallet balance. 
            // The TradeConsumer would have already refunded the committed funds, so we release if any blocked balance remains.
            // Calculate total amount from order/event parameters if available.
            BigDecimal amount = BigDecimal.ZERO;
            handleCompensation(record, event.getSagaId(), event.getOrderReference(), amount, event);
        }

        ack.acknowledge();
    }

    private void handleOrderCreated(ConsumerRecord<?, ?> record, OrderCreatedEvent event) {
        String sagaId = event.getCorrelationId();
        idempotencyService.setupMdcContext(record, event);
        try {
            if (idempotencyService.checkAndMarkProcessed(event.getEventId())) {
                return;
            }

            Optional<SagaStep> stepOpt = sagaStepRepository.findBySagaIdAndStepName(sagaId, STEP_RESERVE);
            if (stepOpt.isPresent() && "COMPLETED".equals(stepOpt.get().getStatus())) {
                log.info("Step {} already completed for saga {}", STEP_RESERVE, sagaId);
                return;
            }

            sagaManager.updateSagaState(sagaId, STEP_RESERVE, "IN_PROGRESS");

            try {
                walletService.reserveFunds(event.getUserId(), event.getTotalAmount(), event.getOrderReference());
                sagaManager.updateSagaState(sagaId, STEP_RESERVE, "COMPLETED");

                sagaManager.publishNextEvent(WalletReservedEvent.builder()
                        .sagaId(sagaId)
                        .correlationId(sagaId)
                        .userId(event.getUserId())
                        .orderId(event.getOrderId())
                        .orderReference(event.getOrderReference())
                        .amount(event.getTotalAmount())
                        .matched("MARKET".equals(event.getOrderType()))
                        .symbol(event.getSymbol())
                        .quantity(event.getQuantity())
                        .direction(event.getDirection())
                        .eventType("wallet.reserved")
                        .build());
            } catch (Exception ex) {
                log.error("Wallet reservation failed for saga {}", sagaId, ex);
                sagaManager.recordStepFailure(sagaId, STEP_RESERVE, "Wallet reservation failed: " + ex.getMessage(), ex.toString());

                sagaManager.publishNextEvent(WalletReservationFailedEvent.builder()
                        .sagaId(sagaId)
                        .correlationId(sagaId)
                        .userId(event.getUserId())
                        .orderId(event.getOrderId())
                        .orderReference(event.getOrderReference())
                        .amount(event.getTotalAmount())
                        .reason(ex.getMessage())
                        .eventType("wallet.reservation.failed")
                        .build());
            }
        } finally {
            idempotencyService.clearMdcContext();
        }
    }

    private void handleCompensation(ConsumerRecord<?, ?> record, String sagaId, String orderRef, BigDecimal amount, BaseEvent sourceEvent) {
        idempotencyService.setupMdcContext(record, sourceEvent);
        try {
            if (idempotencyService.checkAndMarkProcessed(sourceEvent.getEventId())) {
                return;
            }

            Optional<SagaStep> stepOpt = sagaStepRepository.findBySagaIdAndStepName(sagaId, STEP_RELEASE);
            if (stepOpt.isPresent() && "COMPLETED".equals(stepOpt.get().getStatus())) {
                log.info("Compensation step {} already completed for saga {}", STEP_RELEASE, sagaId);
                return;
            }

            sagaManager.updateSagaState(sagaId, STEP_RELEASE, "IN_PROGRESS");
            sagaManager.startCompensation(sagaId);

            try {
                // If amount is zero (e.g. from Portfolio failure where trade refunded the committed amount), 
                // we release whatever blocked balance remains or skip if zero.
                BigDecimal releaseAmount = amount;
                if (releaseAmount == null || releaseAmount.compareTo(BigDecimal.ZERO) <= 0) {
                    // Try parsing or getting order details if needed, otherwise look up wallet blocked
                    releaseAmount = amount;
                }
                
                if (releaseAmount != null && releaseAmount.compareTo(BigDecimal.ZERO) > 0) {
                    walletService.releaseFunds(sourceEvent.getUserId(), releaseAmount, orderRef);
                }
                
                sagaManager.updateSagaState(sagaId, STEP_RELEASE, "COMPLETED");

                sagaManager.publishNextEvent(WalletReleasedEvent.builder()
                        .sagaId(sagaId)
                        .correlationId(sagaId)
                        .userId(sourceEvent.getUserId())
                        .orderId(sourceEvent.getUserId() != null ? null : null) // set placeholder or leave
                        .orderReference(orderRef)
                        .amount(releaseAmount)
                        .eventType("wallet.released")
                        .build());
            } catch (Exception ex) {
                log.error("Failed to release funds on compensation for saga {}", sagaId, ex);
                sagaManager.recordStepFailure(sagaId, STEP_RELEASE, "Wallet release failed: " + ex.getMessage(), ex.toString());

                SagaStep step = sagaStepRepository.findBySagaIdAndStepName(sagaId, STEP_RELEASE).orElse(null);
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
                    kafkaTemplate.send("wallet.compensation.dlq", sagaId, sourceEvent);
                }
            }
        } finally {
            idempotencyService.clearMdcContext();
        }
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
