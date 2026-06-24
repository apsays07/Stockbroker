package com.riseup.backend.portfolio.dto.response;

import java.math.BigDecimal;

public record PortfolioSummaryResponse(
    BigDecimal totalInvested,
    BigDecimal totalCurrentValue,
    BigDecimal totalPnL,
    BigDecimal pnlPercentage,
    Long totalHoldings
) {}
