package com.riseup.auth.dto.response;

public record EmailStatisticsResponse(
    long totalSent,
    long totalFailed,
    long totalPending,
    long totalRetries,
    double averageSendTimeMs
) {}
