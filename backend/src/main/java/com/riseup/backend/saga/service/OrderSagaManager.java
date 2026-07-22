package com.riseup.backend.saga.service;

import com.riseup.backend.kafka.event.BaseEvent;
import com.riseup.backend.kafka.service.KafkaEventPublisher;
import com.riseup.backend.saga.domain.*;
import com.riseup.backend.saga.repository.SagaAuditLogRepository;
import com.riseup.backend.saga.repository.SagaInstanceRepository;
import com.riseup.backend.saga.repository.SagaStepRepository;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import io.micrometer.tracing.Tracer;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Service
@Slf4j
public class OrderSagaManager {

    private final SagaInstanceRepository sagaInstanceRepository;
    private final SagaStepRepository sagaStepRepository;
    private final SagaAuditLogRepository sagaAuditLogRepository;
    private final KafkaEventPublisher kafkaEventPublisher;
    private final MeterRegistry meterRegistry;
    private final Tracer tracer;

    private final Counter startedCounter;
    private final Counter completedCounter;
    private final Counter failedCounter;
    private final Counter compensationSuccessCounter;
    private final Counter compensationFailureCounter;
    private final Timer durationTimer;
    private final Timer compensationDurationTimer;
    private final Counter retryCounter;
    private final Counter timeoutCounter;
    private final Counter dlqCounter;

    public OrderSagaManager(
            SagaInstanceRepository sagaInstanceRepository,
            SagaStepRepository sagaStepRepository,
            SagaAuditLogRepository sagaAuditLogRepository,
            KafkaEventPublisher kafkaEventPublisher,
            MeterRegistry meterRegistry,
            Tracer tracer) {
        this.sagaInstanceRepository = sagaInstanceRepository;
        this.sagaStepRepository = sagaStepRepository;
        this.sagaAuditLogRepository = sagaAuditLogRepository;
        this.kafkaEventPublisher = kafkaEventPublisher;
        this.meterRegistry = meterRegistry;
        this.tracer = tracer;

        // Initialize Metrics
        this.startedCounter = meterRegistry.counter("saga_started_total");
        this.completedCounter = meterRegistry.counter("saga_completed_total");
        this.failedCounter = meterRegistry.counter("saga_failed_total");
        this.compensationSuccessCounter = meterRegistry.counter("saga_compensated_total");
        this.compensationFailureCounter = meterRegistry.counter("saga_compensation_failure_total");
        this.durationTimer = meterRegistry.timer("saga_duration");
        this.compensationDurationTimer = meterRegistry.timer("saga_compensation_duration");
        this.retryCounter = meterRegistry.counter("saga_retry_total");
        this.timeoutCounter = meterRegistry.counter("saga_timeout_total");
        this.dlqCounter = meterRegistry.counter("saga_dlq_total");

        // Active Sagas Gauge
        meterRegistry.gauge("active_sagas", this, manager -> 
                manager.sagaInstanceRepository.countByStatusIn(
                        List.of(SagaStatus.STARTED, SagaStatus.IN_PROGRESS)
                )
        );

        // Stuck Sagas Gauge (> 5 minutes active)
        meterRegistry.gauge("stuck_sagas", this, manager -> {
            Instant fiveMinutesAgo = Instant.now().minus(5, java.time.temporal.ChronoUnit.MINUTES);
            return manager.sagaInstanceRepository.findByStatusInAndStartedAtBefore(
                    List.of(SagaStatus.STARTED, SagaStatus.IN_PROGRESS), fiveMinutesAgo
            ).size();
        });
    }

    @Transactional
    public SagaInstance createSaga(String sagaId, Long orderId, UUID userId, SagaType sagaType) {
        log.info("Starting saga: sagaId={}, orderId={}, type={}", sagaId, orderId, sagaType);
        
        SagaInstance instance = SagaInstance.builder()
                .sagaId(sagaId)
                .sagaType(sagaType)
                .orderId(orderId)
                .userId(userId)
                .status(SagaStatus.STARTED)
                .compensationStatus(CompensationStatus.NOT_REQUIRED)
                .startedAt(Instant.now())
                .totalRetryCount(0)
                .build();
        
        SagaInstance saved = sagaInstanceRepository.save(instance);
        writeAuditLog(sagaId, null, null, "STARTED", "OrderCreatedEvent", "Saga initialized", null, null);
        startedCounter.increment();
        return saved;
    }

    @Transactional
    public void updateSagaState(String sagaId, String stepName, String stepStatus) {
        log.info("Updating saga step state: sagaId={}, step={}, status={}", sagaId, stepName, stepStatus);
        
        SagaInstance instance = sagaInstanceRepository.findBySagaId(sagaId)
                .orElseGet(() -> {
                    log.info("Saga instance not found for ID: {}. Dynamically initializing on-demand.", sagaId);
                    SagaInstance newInstance = SagaInstance.builder()
                            .sagaId(sagaId)
                            .sagaType(SagaType.ORDER)
                            .status(SagaStatus.STARTED)
                            .compensationStatus(CompensationStatus.NOT_REQUIRED)
                            .startedAt(Instant.now())
                            .totalRetryCount(0)
                            .build();
                    startedCounter.increment();
                    return sagaInstanceRepository.save(newInstance);
                });
        
        String oldSagaStatus = instance.getStatus().name();
        if (instance.getStatus() == SagaStatus.STARTED) {
            instance.setStatus(SagaStatus.IN_PROGRESS);
            writeAuditLog(sagaId, null, oldSagaStatus, "IN_PROGRESS", null, "Saga transitioned to IN_PROGRESS", null, null);
        }
        
        instance.setCurrentStep(stepName);
        sagaInstanceRepository.save(instance);

        SagaStep step = sagaStepRepository.findBySagaIdAndStepName(sagaId, stepName)
                .orElse(null);

        String oldStepStatus = (step != null) ? step.getStatus() : null;
        Instant now = Instant.now();

        if (step == null) {
            step = SagaStep.builder()
                    .sagaId(sagaId)
                    .stepName(stepName)
                    .status(stepStatus)
                    .createdAt(now)
                    .build();
            if ("STARTED".equals(stepStatus) || "IN_PROGRESS".equals(stepStatus)) {
                step.setStartedAt(now);
            }
        } else {
            step.setStatus(stepStatus);
            if (("STARTED".equals(stepStatus) || "IN_PROGRESS".equals(stepStatus)) && step.getStartedAt() == null) {
                step.setStartedAt(now);
            }
            if ("COMPLETED".equals(stepStatus) || "FAILED".equals(stepStatus)) {
                step.setCompletedAt(now);
                if (step.getStartedAt() != null) {
                    step.setDurationMs(Duration.between(step.getStartedAt(), now).toMillis());
                }
            }
        }
        sagaStepRepository.save(step);
        writeAuditLog(sagaId, stepName, oldStepStatus, stepStatus, null, "Step updated to " + stepStatus, null, null);
    }

    @Transactional
    public void recordStepFailure(String sagaId, String stepName, String reason, String error) {
        log.warn("Recording saga step failure: sagaId={}, step={}, reason={}", sagaId, stepName, reason);
        
        SagaStep step = sagaStepRepository.findBySagaIdAndStepName(sagaId, stepName)
                .orElse(null);
        
        if (step != null) {
            step.setStatus("FAILED");
            step.setCompletedAt(Instant.now());
            if (step.getStartedAt() != null) {
                step.setDurationMs(Duration.between(step.getStartedAt(), step.getCompletedAt()).toMillis());
            }
            step.setFailureReason(reason);
            step.setLastError(error);
            sagaStepRepository.save(step);
        }

        SagaInstance instance = sagaInstanceRepository.findBySagaId(sagaId).orElse(null);
        if (instance != null) {
            instance.setFailureReason(reason);
            instance.setLastError(error);
            sagaInstanceRepository.save(instance);
        }
        writeAuditLog(sagaId, stepName, (step != null ? "IN_PROGRESS" : null), "FAILED", null, reason, null, null);
    }

    @Transactional
    public void publishNextEvent(BaseEvent event) {
        if (event.getSagaId() != null) {
            Optional<SagaInstance> optional = sagaInstanceRepository.findBySagaId(event.getSagaId());
            optional.ifPresent(instance -> {
                instance.setCurrentEvent(event.getClass().getSimpleName());
                sagaInstanceRepository.save(instance);
            });
            writeAuditLog(event.getSagaId(), null, null, "PUBLISHING_EVENT", event.getClass().getSimpleName(), "Publishing next event", event.getTraceId(), event.getSpanId());
        }
        kafkaEventPublisher.publish(event);
    }

    @Transactional
    public void publishCompensationEvent(BaseEvent event) {
        if (event.getSagaId() != null) {
            Optional<SagaInstance> optional = sagaInstanceRepository.findBySagaId(event.getSagaId());
            optional.ifPresent(instance -> {
                instance.setCurrentEvent(event.getClass().getSimpleName());
                sagaInstanceRepository.save(instance);
            });
            writeAuditLog(event.getSagaId(), null, null, "PUBLISHING_COMPENSATION", event.getClass().getSimpleName(), "Publishing compensation event", event.getTraceId(), event.getSpanId());
        }
        kafkaEventPublisher.publish(event);
    }

    @Transactional
    public void completeSaga(String sagaId) {
        log.info("Saga completed successfully: sagaId={}", sagaId);
        
        SagaInstance instance = sagaInstanceRepository.findBySagaId(sagaId).orElse(null);
        if (instance != null && instance.getStatus() != SagaStatus.COMPLETED) {
            String oldStatus = instance.getStatus().name();
            instance.setStatus(SagaStatus.COMPLETED);
            instance.setCompletedAt(Instant.now());
            sagaInstanceRepository.save(instance);
            
            writeAuditLog(sagaId, null, oldStatus, "COMPLETED", null, "Saga finished successfully", null, null);
            completedCounter.increment();
            durationTimer.record(Duration.between(instance.getStartedAt(), instance.getCompletedAt()).toMillis(), TimeUnit.MILLISECONDS);
        }
    }

    @Transactional
    public void failSaga(String sagaId, String reason) {
        log.error("Saga failed: sagaId={}, reason={}", sagaId, reason);
        
        SagaInstance instance = sagaInstanceRepository.findBySagaId(sagaId).orElse(null);
        if (instance != null && instance.getStatus() != SagaStatus.FAILED) {
            String oldStatus = instance.getStatus().name();
            instance.setStatus(SagaStatus.FAILED);
            instance.setFailureReason(reason);
            instance.setCompletedAt(Instant.now());
            sagaInstanceRepository.save(instance);
            
            writeAuditLog(sagaId, null, oldStatus, "FAILED", null, "Saga failed: " + reason, null, null);
            failedCounter.increment();
        }
    }

    @Transactional
    public void startCompensation(String sagaId) {
        log.info("Starting compensation for saga: {}", sagaId);
        
        SagaInstance instance = sagaInstanceRepository.findBySagaId(sagaId).orElse(null);
        if (instance != null) {
            instance.setCompensationStatus(CompensationStatus.IN_PROGRESS);
            sagaInstanceRepository.save(instance);
            writeAuditLog(sagaId, null, null, "COMPENSATING", null, "Saga compensation started", null, null);
        }
    }

    @Transactional
    public void completeCompensation(String sagaId) {
        log.info("Compensation completed successfully for saga: {}", sagaId);
        
        SagaInstance instance = sagaInstanceRepository.findBySagaId(sagaId).orElse(null);
        if (instance != null) {
            instance.setCompensationStatus(CompensationStatus.COMPLETED);
            sagaInstanceRepository.save(instance);
            writeAuditLog(sagaId, null, null, "COMPENSATED", null, "Saga compensation finished successfully", null, null);
            
            compensationSuccessCounter.increment();
            if (instance.getCompletedAt() != null) {
                compensationDurationTimer.record(Duration.between(instance.getCompletedAt(), Instant.now()).toMillis(), TimeUnit.MILLISECONDS);
            }
        }
    }

    @Transactional
    public void failCompensation(String sagaId, String reason) {
        log.error("Compensation failed for saga: {}, reason={}", sagaId, reason);
        
        SagaInstance instance = sagaInstanceRepository.findBySagaId(sagaId).orElse(null);
        if (instance != null) {
            instance.setCompensationStatus(CompensationStatus.FAILED);
            instance.setLastError(reason);
            sagaInstanceRepository.save(instance);
            writeAuditLog(sagaId, null, null, "COMPENSATION_FAILED", null, "Saga compensation failed: " + reason, null, null);
            
            compensationFailureCounter.increment();
        }
    }

    @Transactional
    public void incrementSagaRetry(String sagaId) {
        Optional<SagaInstance> optional = sagaInstanceRepository.findBySagaId(sagaId);
        optional.ifPresent(instance -> {
            instance.setTotalRetryCount(instance.getTotalRetryCount() + 1);
            sagaInstanceRepository.save(instance);
            retryCounter.increment();
        });
    }

    @Transactional
    public void incrementTimeoutCounter() {
        timeoutCounter.increment();
    }

    @Transactional
    public void incrementDlqCounter() {
        dlqCounter.increment();
    }

    private void writeAuditLog(String sagaId, String stepName, String oldStatus, String newStatus, String eventName, String reason, String traceId, String spanId) {
        try {
            String resolvedTraceId = traceId;
            String resolvedSpanId = spanId;
            if (resolvedTraceId == null || resolvedSpanId == null) {
                if (tracer != null && tracer.currentSpan() != null) {
                    if (resolvedTraceId == null) resolvedTraceId = tracer.currentSpan().context().traceId();
                    if (resolvedSpanId == null) resolvedSpanId = tracer.currentSpan().context().spanId();
                }
            }
            
            SagaAuditLog logEntry = SagaAuditLog.builder()
                    .sagaId(sagaId)
                    .stepName(stepName)
                    .oldStatus(oldStatus)
                    .newStatus(newStatus)
                    .eventName(eventName)
                    .createdAt(Instant.now())
                    .reason(reason)
                    .traceId(resolvedTraceId)
                    .spanId(resolvedSpanId)
                    .build();
            sagaAuditLogRepository.save(logEntry);
        } catch (Exception e) {
            log.error("Failed to write saga audit log for sagaId={}", sagaId, e);
        }
    }
}
