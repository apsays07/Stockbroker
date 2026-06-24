package com.riseup.backend.orders.dto.response;

import com.riseup.backend.core.constants.enums.OrderType;
import com.riseup.backend.core.constants.enums.OrderStatus;
import com.riseup.backend.core.constants.enums.TransactionType;
import java.time.Instant;

public record OrderHistoryResponse(
    Long orderId,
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
