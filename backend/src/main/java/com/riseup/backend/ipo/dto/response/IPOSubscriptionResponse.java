package com.riseup.backend.ipo.dto.response;

import java.math.BigDecimal;
import java.util.UUID;

public record IPOSubscriptionResponse(
    UUID id,
    UUID userId,
    UUID ipoId,
    String symbol,
    Integer sharesBid,
    BigDecimal priceBid,
    boolean allotted,
    String createdAt
) {}
