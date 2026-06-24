package com.riseup.backend.marketdata.dto.response;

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
