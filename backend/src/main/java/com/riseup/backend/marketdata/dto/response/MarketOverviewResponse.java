package com.riseup.backend.marketdata.dto.response;

import java.math.BigDecimal;

public record MarketOverviewResponse(
    String marketStatus,
    Long totalStocks,
    Long gainers,
    Long losers,
    Long unchanged,
    BigDecimal totalMarketCap
) {}
