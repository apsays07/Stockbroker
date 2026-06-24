package com.riseup.backend.notifications.dto.response;

import com.riseup.backend.core.constants.enums.PriceAlertType;
import java.math.BigDecimal;
import java.time.Instant;

public record PriceAlertResponse(
    Long alertId,
    String symbol,
    BigDecimal targetPrice,
    PriceAlertType alertType,
    boolean isActive,
    boolean triggered,
    Instant createdAt
) {}
