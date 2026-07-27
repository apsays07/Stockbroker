package com.riseup.backend.admin.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record AdminUserActivityResponse(
    List<AdminOrderResponse> recentOrders,
    List<AdminWalletTransactionResponse> recentWalletTransactions,
    List<AdminNotificationResponse> recentNotifications
) {
    public record AdminWalletTransactionResponse(
        Long id,
        String transactionType,
        BigDecimal amount,
        BigDecimal balanceAfterTransaction,
        String referenceId,
        String remarks,
        Instant createdAt
    ) {}

    public record AdminNotificationResponse(
        Long id,
        String notificationType,
        String title,
        String message,
        Boolean isRead,
        Instant createdAt
    ) {}
}
