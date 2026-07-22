package com.riseup.backend.admin.dto;

import java.math.BigDecimal;

public record AdminTradingAnalyticsResponse(
    long totalTrades,
    long buyTrades,
    long sellTrades,
    BigDecimal tradeVolume,
    long activeTraders
) {}
