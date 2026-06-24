package com.riseup.backend.reports.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record TradeReportResponse(
    UUID tradeId,
    UUID orderId,
    String symbol,
    Integer quantity,
    BigDecimal price,
    BigDecimal netBrokerage,
    BigDecimal netTaxes,
    String executedAt
) {}
