package com.riseup.backend.marketdata.dto.response;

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
