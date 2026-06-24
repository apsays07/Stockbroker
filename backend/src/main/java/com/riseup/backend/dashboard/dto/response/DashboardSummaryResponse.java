package com.riseup.backend.dashboard.dto.response;

import java.math.BigDecimal;

public record DashboardSummaryResponse(
    BigDecimal walletBalance,
    BigDecimal portfolioValue,
    BigDecimal totalInvested,
    BigDecimal totalPnL,
    BigDecimal pnlPercentage,
    long totalHoldings,
    long totalTrades,
    long watchlistCount,
    long orderCount,
    long pendingOrderCount
) {}
