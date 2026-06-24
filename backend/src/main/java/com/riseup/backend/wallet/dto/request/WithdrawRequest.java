package com.riseup.backend.wallet.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public record WithdrawRequest(
    @NotNull(message = "Amount is required")
    @DecimalMin(value = "1", message = "Withdrawal amount must be at least 1")
    BigDecimal amount
) {}
