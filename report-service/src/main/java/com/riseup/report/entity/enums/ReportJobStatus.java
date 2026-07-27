package com.riseup.report.entity.enums;

public enum ReportJobStatus {
    SUBMITTED,
    QUEUED,
    GENERATING,
    UPLOADING,
    COMPLETED,
    FAILED,
    RETRYING,
    CANCELLED,
    DEAD_LETTER,
    CORRUPTED,
    SUPERSEDED,
    ARCHIVED,
    RESTORING,
    RESTORED,
    CORRUPTION_FAILED_TERMINAL
}
