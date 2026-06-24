package com.riseup.backend.dashboard.dto.response;

import java.math.BigDecimal;

public record TradeAnalyticsResponse(
    long totalTrades,
    long buyTrades,
    long sellTrades,
    BigDecimal totalBuyValue,
    BigDecimal totalSellValue
) {}
