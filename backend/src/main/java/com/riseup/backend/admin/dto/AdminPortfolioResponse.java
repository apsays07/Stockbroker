package com.riseup.backend.admin.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record AdminPortfolioResponse(
    UUID userId,
    String userEmail,
    BigDecimal investedAmount,
    BigDecimal currentValue,
    BigDecimal profitLoss
) {}
