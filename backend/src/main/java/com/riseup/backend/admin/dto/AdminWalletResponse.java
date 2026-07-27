package com.riseup.backend.admin.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record AdminWalletResponse(
    UUID userId,
    String userEmail,
    BigDecimal balance,
    BigDecimal totalDeposits,
    BigDecimal totalWithdrawals
) {}
