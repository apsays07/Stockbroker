package com.riseup.market.dto;

import java.math.BigDecimal;

public record VolumeShockerResponse(
    String symbol,
    String companyName,
    BigDecimal currentPrice,
    Long volume
) {}
