package com.riseup.backend.admin.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record AdminOrderResponse(
    Long id,
    String orderReference,
    UUID userId,
    String userEmail,
    String symbol,
    String orderType,
    String transactionType,
    Integer quantity,
    Integer filledQuantity,
    BigDecimal limitPrice,
    BigDecimal executionPrice,
    BigDecimal totalAmount,
    String status,
    Instant createdAt,
    Instant updatedAt
) {}
