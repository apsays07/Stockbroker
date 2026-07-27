package com.riseup.backend.saga.domain;

import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "saga_instances")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SagaInstance {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    @Column(name = "saga_id", nullable = false, unique = true)
    private String sagaId;

    @Enumerated(EnumType.STRING)
    @Column(name = "saga_type", nullable = false)
    private SagaType sagaType;

    @Column(name = "order_id")
    private Long orderId;

    @Column(name = "user_id")
    private UUID userId;

    @Column(name = "current_step")
    private String currentStep;

    @Column(name = "current_event")
    private String currentEvent;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private SagaStatus status;

    @Enumerated(EnumType.STRING)
    @Column(name = "compensation_status", nullable = false)
    @Builder.Default
    private CompensationStatus compensationStatus = CompensationStatus.NOT_REQUIRED;

    @Column(name = "started_at", nullable = false)
    private Instant startedAt;

    @Column(name = "completed_at")
    private Instant completedAt;

    @Column(name = "total_retry_count", nullable = false)
    @Builder.Default
    private int totalRetryCount = 0;

    @Column(name = "failure_reason")
    private String failureReason;

    @Column(name = "last_error")
    private String lastError;

    @Version
    @Column(name = "version", nullable = false)
    @Builder.Default
    private Long version = 0L;
}
