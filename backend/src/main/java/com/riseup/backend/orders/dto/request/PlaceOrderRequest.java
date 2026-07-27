package com.riseup.backend.orders.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import com.riseup.backend.core.constants.enums.OrderType;
import com.riseup.backend.core.constants.enums.TransactionType;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public record PlaceOrderRequest(
    @NotBlank(message = "Stock symbol is required")
    @Schema(example = "TCS")
    String symbol,

    @NotNull(message = "Order type is required")
    @Schema(example = "LIMIT")
    OrderType orderType,

    @NotNull(message = "Transaction type is required")
    @Schema(example = "BUY")
    TransactionType transactionType,

    @NotNull(message = "Quantity is required")
    @Min(value = 1, message = "Quantity must be greater than zero")
    @Schema(example = "10")
    Integer quantity,

    @Schema(example = "3500.00")
    BigDecimal limitPrice
) {}
