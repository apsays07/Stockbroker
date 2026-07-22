package com.riseup.backend.kafka.event;

import lombok.*;
import lombok.experimental.SuperBuilder;

import java.time.Instant;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public abstract class BaseEvent {

    @Builder.Default
    private String eventId = UUID.randomUUID().toString();

    private String eventType;

    @Builder.Default
    private String eventVersion = "v1";

    @Builder.Default
    private Instant timestamp = Instant.now();

    private String correlationId;

    private String spanId;

    private String sagaId;

    private UUID userId;

    @Builder.Default
    private String tenantId = "riseup-enterprise";

    private String traceId;

    @Builder.Default
    private String originService = "riseup-backend";

    @Builder.Default
    private String schemaVersion = "1.0.0";
}
