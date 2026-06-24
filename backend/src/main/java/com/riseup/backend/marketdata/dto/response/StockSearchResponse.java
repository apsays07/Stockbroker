package com.riseup.backend.marketdata.dto.response;

import java.math.BigDecimal;

public record StockSearchResponse(
    String symbol,
    String companyName,
    BigDecimal currentPrice
) {}
