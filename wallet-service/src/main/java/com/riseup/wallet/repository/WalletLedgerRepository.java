package com.riseup.wallet.repository;

import com.riseup.wallet.entity.WalletLedger;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

@Repository
public interface WalletLedgerRepository extends JpaRepository<WalletLedger, Long> {
    List<WalletLedger> findByWalletId(Long walletId);

    @Query("SELECT COALESCE(SUM(CASE WHEN wl.entryType = 'CREDIT' THEN wl.amount ELSE -wl.amount END), 0) " +
           "FROM WalletLedger wl WHERE wl.wallet.id = :walletId")
    BigDecimal calculateLedgerBalanceByWalletId(@Param("walletId") Long walletId);
}
