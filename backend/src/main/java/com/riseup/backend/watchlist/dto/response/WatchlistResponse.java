package com.riseup.backend.watchlist.dto.response;

import com.riseup.backend.core.constants.enums.MarketStatus;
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
