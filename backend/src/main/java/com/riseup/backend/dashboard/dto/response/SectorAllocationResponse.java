package com.riseup.backend.dashboard.dto.response;

import java.math.BigDecimal;

public record SectorAllocationResponse(
    String sector,
    BigDecimal value,
    BigDecimal percentage
) {}
