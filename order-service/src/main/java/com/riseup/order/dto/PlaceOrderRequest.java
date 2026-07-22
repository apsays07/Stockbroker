package com.riseup.order.dto;

import com.riseup.order.entity.OrderType;
import com.riseup.order.entity.ProductType;
import com.riseup.order.entity.TransactionType;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public record PlaceOrderRequest(
    @NotBlank(message = "Stock symbol is required")
    String symbol,

    @NotNull(message = "Order type is required")
    OrderType orderType,

    @NotNull(message = "Transaction type is required")
    TransactionType transactionType,

    @NotNull(message = "Product type is required")
    ProductType productType,

    @NotNull(message = "Quantity is required")
    @Min(value = 1, message = "Quantity must be greater than zero")
    Integer quantity,

    BigDecimal limitPrice
) {}
