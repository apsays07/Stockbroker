package com.riseup.backend.orders.dto.request;

import jakarta.validation.constraints.NotNull;
import java.util.UUID;

public record CancelOrderRequest(
    @NotNull(message = "Order ID is required")
    UUID orderId,

    @NotNull(message = "User ID is required")
    UUID userId
) {}
