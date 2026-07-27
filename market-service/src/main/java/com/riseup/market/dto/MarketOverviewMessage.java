package com.riseup.market.dto;

import java.math.BigDecimal;
import java.time.Instant;

public record MarketOverviewMessage(
    String marketStatus,
    long gainers,
    long losers,
    long unchanged,
    BigDecimal totalMarketCap,
    Instant timestamp
) {}
