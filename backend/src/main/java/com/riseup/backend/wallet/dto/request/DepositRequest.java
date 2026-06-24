package com.riseup.backend.wallet.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public record DepositRequest(
    @NotNull(message = "Amount is required")
    @DecimalMin(value = "1", message = "Deposit amount must be at least 1")
    BigDecimal amount
) {}
