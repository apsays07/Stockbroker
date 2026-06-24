package com.riseup.backend.wallet.repository;

import com.riseup.backend.wallet.domain.WalletTransaction;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface WalletTransactionRepository extends JpaRepository<WalletTransaction, Long> {

    Page<WalletTransaction> findByUser_Id(UUID userId, Pageable pageable);

    List<WalletTransaction> findByUser_IdOrderByCreatedAtDesc(UUID userId);
}
