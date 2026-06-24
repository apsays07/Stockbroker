package com.riseup.backend.trades.dto.response;

import java.math.BigDecimal;

public record TradeSummaryResponse(
    long totalTrades,
    long buyTrades,
    long sellTrades,
    BigDecimal totalBuyValue,
    BigDecimal totalSellValue
) {}
