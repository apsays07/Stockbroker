package com.riseup.backend.saga.domain;

import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "saga_audit_log")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SagaAuditLog {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    @Column(name = "saga_id", nullable = false)
    private String sagaId;

    @Column(name = "step_name")
    private String stepName;

    @Column(name = "old_status")
    private String oldStatus;

    @Column(name = "new_status", nullable = false)
    private String newStatus;

    @Column(name = "event_name")
    private String eventName;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "reason")
    private String reason;

    @Column(name = "trace_id")
    private String traceId;

    @Column(name = "span_id")
    private String spanId;
}
