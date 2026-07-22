package com.riseup.users.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record AdminWalletResponse(
    UUID userId,
    String userEmail,
    BigDecimal balance,
    BigDecimal totalDeposits,
    BigDecimal totalWithdrawals
) {}
