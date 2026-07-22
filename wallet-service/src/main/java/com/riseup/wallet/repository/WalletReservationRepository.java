package com.riseup.wallet.repository;

import com.riseup.wallet.entity.WalletReservation;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface WalletReservationRepository extends JpaRepository<WalletReservation, Long> {
    Optional<WalletReservation> findByOrderReference(String orderReference);
    Page<WalletReservation> findByWalletUserIdOrderByCreatedAtDesc(UUID userId, Pageable pageable);
    List<WalletReservation> findByStatusAndCreatedAtBefore(String status, Instant timestamp);

    @Query("SELECT COALESCE(SUM(wr.amount), 0) FROM WalletReservation wr WHERE wr.wallet.id = :walletId AND wr.status = 'RESERVED'")
    BigDecimal sumReservedAmountByWalletId(@Param("walletId") Long walletId);
}
