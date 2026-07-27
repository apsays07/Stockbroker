package com.riseup.report.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ReportDownloadResponse {
    private String reportId;
    private String downloadUrl;
    private Instant expiresAt;
    private String checksumSha256;
}
