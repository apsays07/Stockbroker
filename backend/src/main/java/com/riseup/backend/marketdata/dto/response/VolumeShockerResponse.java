package com.riseup.backend.marketdata.dto.response;

import java.math.BigDecimal;

public record VolumeShockerResponse(
    String symbol,
    String companyName,
    BigDecimal currentPrice,
    Long volume
) {}
