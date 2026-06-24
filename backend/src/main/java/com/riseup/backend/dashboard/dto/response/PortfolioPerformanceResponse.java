package com.riseup.backend.dashboard.dto.response;

import java.math.BigDecimal;

public record PortfolioPerformanceResponse(
    String symbol,
    String companyName,
    BigDecimal investedValue,
    BigDecimal currentValue,
    BigDecimal pnl,
    BigDecimal pnlPercentage
) {}
