package com.riseup.backend.marketdata.dto.response;

import java.math.BigDecimal;

public record TopLoserResponse(
    String symbol,
    String companyName,
    BigDecimal currentPrice,
    BigDecimal previousClose,
    BigDecimal percentChange
) {}
