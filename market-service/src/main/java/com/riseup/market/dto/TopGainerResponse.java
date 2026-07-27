package com.riseup.market.dto;

import java.math.BigDecimal;

public record TopGainerResponse(
    String symbol,
    String companyName,
    BigDecimal currentPrice,
    BigDecimal previousClose,
    BigDecimal percentChange
) {}
