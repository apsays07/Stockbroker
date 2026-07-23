package com.riseup.report.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ReportJobResponse {
    private String jobId;
    private String reportType;
    private String format;
    private String status;
    private Instant snapshotTimestamp;
}
