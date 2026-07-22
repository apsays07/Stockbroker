package com.riseup.market.dto;

import java.math.BigDecimal;

public record MarketOverviewResponse(
    String marketStatus,
    long totalStocks,
    long gainers,
    long losers,
    long unchanged,
    BigDecimal totalMarketCap
) {}
