package com.riseup.backend.admin.dto;

public record AdminUserAnalyticsResponse(
    long registrationsToday,
    long registrationsThisMonth,
    long activeUsers,
    long suspendedUsers
) {}
