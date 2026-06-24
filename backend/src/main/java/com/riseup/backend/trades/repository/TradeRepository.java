package com.riseup.backend.trades.repository;

import com.riseup.backend.trades.domain.Trade;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface TradeRepository extends JpaRepository<Trade, Long> {
    Page<Trade> findByUser_IdOrderByCreatedAtDesc(UUID userId, Pageable pageable);
    List<Trade> findByUser_Id(UUID userId);
    long countByUser_Id(UUID userId);
}
