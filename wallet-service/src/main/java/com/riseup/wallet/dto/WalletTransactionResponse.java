package com.riseup.wallet.dto;

import java.math.BigDecimal;
import java.time.Instant;

public record WalletTransactionResponse(
    String transactionType,
    BigDecimal amount,
    String referenceId,
    String remarks,
    Instant createdAt
) {}
