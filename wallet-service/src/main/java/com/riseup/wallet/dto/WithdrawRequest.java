package com.riseup.wallet.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public record WithdrawRequest(
    @NotNull(message = "Amount cannot be null")
    @DecimalMin(value = "0.0001", message = "Amount must be greater than zero")
    BigDecimal amount
) {}
