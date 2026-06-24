package com.riseup.backend.reports.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record PnLReportResponse(
    UUID userId,
    BigDecimal totalRealizedPnL,
    BigDecimal totalUnrealizedPnL,
    String calculatedAt
) {}
