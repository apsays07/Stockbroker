package com.riseup.backend.wallet.repository;

import com.riseup.backend.wallet.domain.WalletTransaction;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Repository
public interface WalletTransactionRepository extends JpaRepository<WalletTransaction, Long> {

    Page<WalletTransaction> findByUser_Id(UUID userId, Pageable pageable);

    List<WalletTransaction> findByUser_IdOrderByCreatedAtDesc(UUID userId);

    @Query("SELECT COALESCE(SUM(wt.amount), 0) FROM WalletTransaction wt WHERE wt.transactionType = 'DEPOSIT' AND wt.createdAt >= :time")
    BigDecimal sumDepositsAfter(@Param("time") Instant time);

    @Query("SELECT COALESCE(SUM(wt.amount), 0) FROM WalletTransaction wt WHERE wt.transactionType = 'WITHDRAWAL' AND wt.createdAt >= :time")
    BigDecimal sumWithdrawalsAfter(@Param("time") Instant time);

    @Query("SELECT COALESCE(SUM(wt.amount), 0) FROM WalletTransaction wt WHERE wt.wallet.id = :walletId AND wt.transactionType = 'DEPOSIT'")
    BigDecimal sumDepositsByWalletId(@Param("walletId") Long walletId);

    @Query("SELECT COALESCE(SUM(wt.amount), 0) FROM WalletTransaction wt WHERE wt.wallet.id = :walletId AND wt.transactionType = 'WITHDRAWAL'")
    BigDecimal sumWithdrawalsByWalletId(@Param("walletId") Long walletId);
}
