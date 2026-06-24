package com.riseup.backend.marketdata.dto.response;

import java.math.BigDecimal;
import java.time.Instant;

public record MarketOverviewMessage(
    String marketStatus,
    Long gainers,
    Long losers,
    Long unchanged,
    BigDecimal totalMarketCap,
    Instant timestamp
) {}
