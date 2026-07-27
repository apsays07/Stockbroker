package com.riseup.order.dto;

import com.riseup.order.entity.OrderStatus;
import com.riseup.order.entity.OrderType;
import com.riseup.order.entity.ProductType;
import com.riseup.order.entity.TransactionType;
import java.math.BigDecimal;
import java.time.Instant;

public record OrderResponse(
    Long id,
    String orderReference,
    String symbol,
    OrderType orderType,
    TransactionType transactionType,
    ProductType productType,
    Integer quantity,
    Integer filledQuantity,
    Integer remainingQuantity,
    BigDecimal limitPrice,
    BigDecimal executionPrice,
    OrderStatus status,
    Instant createdAt
) {}
