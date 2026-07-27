package com.riseup.backend.audit.dto;

import java.util.List;

public record AuditStatisticsResponse(
    long totalEvents,
    long successfulEvents,
    long failedEvents,
    long loginCount,
    long failedLoginCount,
    long ordersToday,
    long walletTransactionsToday,
    List<UserActivityCount> mostActiveUsers
) {}
