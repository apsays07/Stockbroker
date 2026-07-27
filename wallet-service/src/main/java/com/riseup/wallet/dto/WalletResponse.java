package com.riseup.wallet.dto;

import java.math.BigDecimal;

public record WalletResponse(
    BigDecimal availableBalance,
    BigDecimal blockedBalance
) {}
