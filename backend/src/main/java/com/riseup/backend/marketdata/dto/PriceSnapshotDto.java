package com.riseup.backend.marketdata.dto;

import java.math.BigDecimal;
import java.time.Instant;

public record PriceSnapshotDto(
    String symbol,
    BigDecimal price,
    BigDecimal change,
    BigDecimal percentChange,
    Instant timestamp
) {}
