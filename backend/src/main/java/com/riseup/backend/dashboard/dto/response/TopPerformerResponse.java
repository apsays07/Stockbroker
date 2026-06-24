package com.riseup.backend.dashboard.dto.response;

import java.math.BigDecimal;

public record TopPerformerResponse(
    String symbol,
    BigDecimal pnlPercentage
) {}
