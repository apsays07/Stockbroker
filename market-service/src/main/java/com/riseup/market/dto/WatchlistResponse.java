package com.riseup.market.dto;

import com.riseup.market.entity.MarketStatus;
import java.math.BigDecimal;
import java.time.Instant;

public record WatchlistResponse(
    String symbol,
    String companyName,
    BigDecimal currentPrice,
    BigDecimal dayHigh,
    BigDecimal dayLow,
    String sector,
    MarketStatus marketStatus,
    Instant addedAt
) {}
