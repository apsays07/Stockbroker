package com.riseup.backend.wallet.service;

import com.riseup.backend.wallet.dto.request.DepositRequest;
import com.riseup.backend.wallet.dto.request.WithdrawRequest;
import com.riseup.backend.wallet.dto.response.WalletResponse;
import com.riseup.backend.wallet.dto.response.WalletTransactionResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

public interface WalletService {

    WalletResponse getWallet(UUID userId);

    WalletResponse deposit(UUID userId, DepositRequest request);

    WalletResponse withdraw(UUID userId, WithdrawRequest request);

    Page<WalletTransactionResponse> getTransactions(UUID userId, Pageable pageable);

    void reserveFunds(UUID userId, java.math.BigDecimal amount, String orderReference);
    void releaseFunds(UUID userId, java.math.BigDecimal amount, String orderReference);
    void commitReservedFunds(UUID userId, java.math.BigDecimal amount, String orderReference);
}
