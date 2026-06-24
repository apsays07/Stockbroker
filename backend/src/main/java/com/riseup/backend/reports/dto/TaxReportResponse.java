package com.riseup.backend.reports.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record TaxReportResponse(
    UUID userId,
    int financialYear,
    BigDecimal shortTermCapitalGains,
    BigDecimal longTermCapitalGains,
    BigDecimal estimatedTaxLiability
) {}
