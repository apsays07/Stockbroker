package com.riseup.backend.kafka.event;

import lombok.*;
import lombok.experimental.SuperBuilder;

import java.util.UUID;

@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class ReportFailedEvent extends BaseEvent {
    private String reportId;
    private UUID userId;
    private String reportType;
    private String format;
    private String reason;
    private String severity; // WARNING, CRITICAL, FATAL
    @Builder.Default
    private String schemaVersion = "1.0";
}
