package com.riseup.market.dto;

import java.math.BigDecimal;

public record StockResponse(
    String symbol,
    String companyName,
    String sector,
    BigDecimal currentPrice,
    BigDecimal dayHigh,
    BigDecimal dayLow,
    Long volume,
    BigDecimal marketCap,
    String marketStatus
) {}
