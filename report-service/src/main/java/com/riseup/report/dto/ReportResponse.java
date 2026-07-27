package com.riseup.report.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ReportResponse {
    private String id;
    private UUID userId;
    private String reportType;
    private String format;
    private String storageUri;
    private String checksumSha256;
    private Long sizeBytes;
    private int templateVersion;
    private String status;
    private Instant snapshotTimestamp;
    private Instant expiresAt;
    private Instant createdAt;
}
