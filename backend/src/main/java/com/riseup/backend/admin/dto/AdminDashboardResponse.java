package com.riseup.backend.admin.dto;

import java.math.BigDecimal;

public record AdminDashboardResponse(
    long totalUsers,
    long activeUsers,
    long suspendedUsers,
    long blockedUsers,
    long totalOrders,
    long pendingOrders,
    long executedOrders,
    long todayTrades,
    BigDecimal todayVolume,
    BigDecimal totalWalletBalance,
    long todayRegistrations,
    BigDecimal todayDeposits,
    BigDecimal todayWithdrawals,
    long todayOrders,
    long activeSessions,
    long totalAlerts,
    long totalNotifications,
    long executedOrdersToday
) {}
