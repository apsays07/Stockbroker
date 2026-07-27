package com.riseup.backend.kafka.event;

import lombok.*;
import lombok.experimental.SuperBuilder;

import java.util.UUID;

@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class ReportCompletedEvent extends BaseEvent {
    private String reportId;
    private UUID userId;
    private String reportType;
    private String format;
    private String storageUri;
    private String checksumSha256;
    private Long sizeBytes;
    @Builder.Default
    private String schemaVersion = "1.0";
}
