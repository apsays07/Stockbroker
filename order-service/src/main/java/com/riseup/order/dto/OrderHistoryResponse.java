package com.riseup.order.dto;

import com.riseup.order.entity.OrderStatus;
import com.riseup.order.entity.OrderType;
import com.riseup.order.entity.TransactionType;
import java.time.Instant;

public record OrderHistoryResponse(
    Long id,
    String orderReference,
    String symbol,
    OrderType orderType,
    TransactionType transactionType,
    Integer quantity,
    Integer filledQuantity,
    Integer remainingQuantity,
    OrderStatus status,
    Instant createdAt
) {}
