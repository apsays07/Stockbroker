package com.riseup.backend.wallet.dto.response;

import java.math.BigDecimal;

public record WalletResponse(
    BigDecimal availableBalance,
    BigDecimal blockedBalance,
    BigDecimal totalBalance
) {
    public WalletResponse(BigDecimal availableBalance, BigDecimal blockedBalance) {
        this(availableBalance, blockedBalance, availableBalance.add(blockedBalance));
    }
}
