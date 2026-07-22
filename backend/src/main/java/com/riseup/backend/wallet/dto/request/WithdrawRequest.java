package com.riseup.backend.wallet.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public record WithdrawRequest(
    @NotNull(message = "Amount is required")
    @DecimalMin(value = "1", message = "Withdrawal amount must be at least 1")
    @Schema(example = "10000.00")
    BigDecimal amount
) {}
