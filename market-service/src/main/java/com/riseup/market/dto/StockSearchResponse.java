package com.riseup.market.dto;

import java.math.BigDecimal;

public record StockSearchResponse(
    String symbol,
    String companyName,
    BigDecimal currentPrice
) {}
