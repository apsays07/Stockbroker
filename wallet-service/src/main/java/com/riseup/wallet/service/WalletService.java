package com.riseup.wallet.service;

import com.riseup.wallet.dto.WalletResponse;
import com.riseup.wallet.dto.WalletTransactionResponse;
import com.riseup.wallet.dto.WalletReservationResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.util.UUID;

public interface WalletService {
    
    WalletResponse getWallet(UUID userId);
    
    BigDecimal getBalance(UUID userId);
    
    WalletResponse deposit(UUID userId, BigDecimal amount, String idempotencyKey);
    
    WalletResponse withdraw(UUID userId, BigDecimal amount, String idempotencyKey);
    
    void reserveFunds(UUID userId, BigDecimal amount, String orderReference, String idempotencyKey);
    
    void releaseFunds(UUID userId, BigDecimal amount, String orderReference, String idempotencyKey);
    
    void commitReservedFunds(UUID userId, BigDecimal amount, String orderReference, String idempotencyKey);

    void expireReservation(String orderReference);
    
    Page<WalletTransactionResponse> getTransactions(UUID userId, Pageable pageable);
    
    Page<WalletReservationResponse> getReservations(UUID userId, Pageable pageable);

    void verifyLedgerConsistency(UUID userId);
}
