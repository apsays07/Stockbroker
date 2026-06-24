package com.riseup.backend.ipo.dto.response;

import java.math.BigDecimal;
import java.util.UUID;

public record IPOResponse(
    UUID id,
    String companyName,
    String symbol,
    BigDecimal priceBandLower,
    BigDecimal priceBandUpper,
    Long issueSize,
    String openDate,
    String closeDate
) {}
