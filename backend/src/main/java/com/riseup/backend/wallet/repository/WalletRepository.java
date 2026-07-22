package com.riseup.backend.wallet.repository;

import com.riseup.backend.wallet.domain.Wallet;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface WalletRepository extends JpaRepository<Wallet, Long> {

    Optional<Wallet> findByUserId(UUID userId);

    boolean existsByUserId(UUID userId);

    @Query("SELECT COALESCE(SUM(w.availableBalance + w.blockedBalance), 0) FROM Wallet w")
    BigDecimal sumTotalBalance();
}
