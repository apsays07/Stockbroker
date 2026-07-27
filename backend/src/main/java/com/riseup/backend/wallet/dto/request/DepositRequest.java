package com.riseup.backend.wallet.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public record DepositRequest(
    @NotNull(message = "Amount is required")
    @DecimalMin(value = "1", message = "Deposit amount must be at least 1")
    @Schema(example = "50000.00")
    BigDecimal amount
) {}
