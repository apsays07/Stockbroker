package com.riseup.backend.notifications.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import com.riseup.backend.core.constants.enums.PriceAlertType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public record CreatePriceAlertRequest(
    @NotBlank(message = "Stock symbol is required")
    @Schema(example = "TCS")
    String symbol,

    @NotNull(message = "Target price is required")
    @DecimalMin(value = "0.01", message = "Target price must be greater than zero")
    @Schema(example = "3600.00")
    BigDecimal targetPrice,

    @NotNull(message = "Alert type is required")
    @Schema(example = "ABOVE")
    PriceAlertType alertType
) {}
