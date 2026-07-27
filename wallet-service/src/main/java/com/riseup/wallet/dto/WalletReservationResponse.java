package com.riseup.wallet.dto;

import java.math.BigDecimal;
import java.time.Instant;

public record WalletReservationResponse(
    String orderReference,
    BigDecimal amount,
    String status,
    Instant createdAt
) {}
