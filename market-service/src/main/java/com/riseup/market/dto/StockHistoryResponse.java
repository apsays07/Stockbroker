package com.riseup.market.dto;

import java.math.BigDecimal;
import java.time.Instant;

public record StockHistoryResponse(
    BigDecimal openPrice,
    BigDecimal highPrice,
    BigDecimal lowPrice,
    BigDecimal closePrice,
    Long volume,
    Instant recordedAt
) {}
