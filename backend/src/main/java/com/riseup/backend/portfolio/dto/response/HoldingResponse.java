package com.riseup.backend.portfolio.dto.response;

import java.math.BigDecimal;

public record HoldingResponse(
    String symbol,
    String companyName,
    Integer quantity,
    BigDecimal averagePrice,
    BigDecimal investedValue,
    BigDecimal currentPrice,
    BigDecimal currentValue,
    BigDecimal unrealizedPnL,
    BigDecimal pnlPercentage
) {}
