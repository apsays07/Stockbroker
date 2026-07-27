package com.riseup.backend.saga.scheduler;

import com.riseup.backend.saga.domain.SagaInstance;
import com.riseup.backend.saga.domain.SagaStatus;
import com.riseup.backend.saga.domain.SagaStep;
import com.riseup.backend.saga.repository.SagaInstanceRepository;
import com.riseup.backend.saga.repository.SagaStepRepository;
import com.riseup.backend.saga.repository.SagaAuditLogRepository;
import com.riseup.backend.saga.service.OrderSagaManager;
import com.riseup.backend.kafka.event.PortfolioUpdateFailedEvent;
import com.riseup.backend.kafka.event.TradeExecutionFailedEvent;
import com.riseup.backend.orders.service.OrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
@Slf4j
public class SagaScheduler {

    private final SagaInstanceRepository sagaInstanceRepository;
    private final SagaStepRepository sagaStepRepository;
    private final SagaAuditLogRepository sagaAuditLogRepository;
    private final OrderSagaManager sagaManager;
    private final OrderService orderService;
    private final io.micrometer.observation.ObservationRegistry observationRegistry;

    @Scheduled(fixedDelay = 60000) // run every minute
    @Transactional
    public void monitorSagaTimeouts() {
        io.micrometer.observation.Observation.createNotStarted("job.saga-timeouts", observationRegistry)
            .observe(() -> {
                log.debug("Scanning for stuck or timed-out sagas...");
                Instant tenMinutesAgo = Instant.now().minus(10, ChronoUnit.MINUTES);

                List<SagaInstance> timedOutSagas = sagaInstanceRepository.findByStatusInAndStartedAtBefore(
                        List.of(SagaStatus.STARTED, SagaStatus.IN_PROGRESS), tenMinutesAgo
                );

                for (SagaInstance instance : timedOutSagas) {
                    log.warn("Saga {} has timed out. Initiating compensation.", instance.getSagaId());
                    sagaManager.incrementTimeoutCounter();
                    sagaManager.failSaga(instance.getSagaId(), "Saga Timeout");
                    sagaManager.startCompensation(instance.getSagaId());
                    
                    triggerTimeoutCompensation(instance);
                }
            });
    }

    private void triggerTimeoutCompensation(SagaInstance instance) {
        String sagaId = instance.getSagaId();
        List<SagaStep> steps = sagaStepRepository.findBySagaId(sagaId);

        boolean hasPortfolio = steps.stream().anyMatch(s -> "PORTFOLIO_UPDATE".equals(s.getStepName()) && "COMPLETED".equals(s.getStatus()));
        boolean hasTrade = steps.stream().anyMatch(s -> "TRADE_EXECUTE".equals(s.getStepName()) && "COMPLETED".equals(s.getStatus()));
        boolean hasWallet = steps.stream().anyMatch(s -> "WALLET_RESERVE".equals(s.getStepName()) && "COMPLETED".equals(s.getStatus()));

        if (hasPortfolio) {
            log.info("Portfolio was updated. Triggering portfolio failure compensation for saga: {}", sagaId);
            sagaManager.publishCompensationEvent(PortfolioUpdateFailedEvent.builder()
                    .sagaId(sagaId)
                    .correlationId(sagaId)
                    .userId(instance.getUserId())
                    .orderId(instance.getOrderId())
                    .eventType("portfolio.update.failed")
                    .reason("Saga Timeout")
                    .build());
        } else if (hasTrade || hasWallet) {
            log.info("Trade/Wallet was completed. Triggering trade failure compensation for saga: {}", sagaId);
            sagaManager.publishCompensationEvent(TradeExecutionFailedEvent.builder()
                    .sagaId(sagaId)
                    .correlationId(sagaId)
                    .userId(instance.getUserId())
                    .orderId(instance.getOrderId())
                    .eventType("trade.execution.failed")
                    .reason("Saga Timeout")
                    .build());
        } else {
            log.info("No active steps executed for saga: {}. Cancelling order directly.", sagaId);
            try {
                if (instance.getOrderId() != null) {
                    orderService.rejectOrder(instance.getOrderId(), "Saga Timeout");
                }
                sagaManager.completeCompensation(sagaId);
            } catch (Exception e) {
                log.error("Failed to cancel order directly on timeout for saga {}", sagaId, e);
                sagaManager.failCompensation(sagaId, e.getMessage());
            }
        }
    }

    @Scheduled(cron = "0 0 0 * * ?") // run daily at midnight
    @Transactional
    public void purgeExpiredSagas() {
        io.micrometer.observation.Observation.createNotStarted("job.saga-purge", observationRegistry)
            .observe(() -> {
                log.info("Starting daily saga database log cleanup...");
                Instant thirtyDaysAgo = Instant.now().minus(30, ChronoUnit.DAYS);

                try {
                    sagaInstanceRepository.deleteByCompletedAtBefore(thirtyDaysAgo);
                    sagaStepRepository.deleteByCreatedAtBefore(thirtyDaysAgo);
                    sagaAuditLogRepository.deleteByCreatedAtBefore(thirtyDaysAgo);
                    log.info("Saga log cleanup finished successfully.");
                } catch (Exception e) {
                    log.error("Failed during saga database log cleanup", e);
                }
            });
    }
}
