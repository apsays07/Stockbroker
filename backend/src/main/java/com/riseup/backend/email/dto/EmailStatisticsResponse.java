package com.riseup.backend.email.dto;

public record EmailStatisticsResponse(
    long totalSent,
    long totalFailed,
    long totalPending,
    long totalRetries,
    double averageSendTimeMs
) {}
