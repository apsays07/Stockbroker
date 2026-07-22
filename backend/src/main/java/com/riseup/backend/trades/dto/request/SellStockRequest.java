package com.riseup.backend.trades.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record SellStockRequest(
    @NotBlank(message = "Stock symbol cannot be blank")
    @Schema(example = "TCS")
    String symbol,

    @NotNull(message = "Quantity is required")
    @Min(value = 1, message = "Quantity must be greater than zero")
    @Schema(example = "5")
    Integer quantity
) {}
