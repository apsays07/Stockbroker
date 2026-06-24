package com.riseup.backend.reports.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record PortfolioReportResponse(
    UUID userId,
    BigDecimal totalAssetsValuation,
    BigDecimal cashBalance,
    String auditedAt
) {}
