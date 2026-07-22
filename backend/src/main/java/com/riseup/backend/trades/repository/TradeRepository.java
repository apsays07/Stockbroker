package com.riseup.backend.trades.repository;

import com.riseup.backend.trades.domain.Trade;
import com.riseup.backend.core.constants.enums.TradeType;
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
public interface TradeRepository extends JpaRepository<Trade, Long> {
    Page<Trade> findByUser_IdOrderByCreatedAtDesc(UUID userId, Pageable pageable);
    List<Trade> findByUser_Id(UUID userId);
    long countByUser_Id(UUID userId);
    java.util.Optional<Trade> findByOrderId(Long orderId);
    
    long countByCreatedAtAfter(Instant time);
    long countByTradeType(TradeType tradeType);
    
    @Query("SELECT COALESCE(SUM(t.totalAmount), 0) FROM Trade t")
    BigDecimal sumTotalAmount();
    
    @Query("SELECT COALESCE(SUM(t.totalAmount), 0) FROM Trade t WHERE t.createdAt >= :time")
    BigDecimal sumTotalAmountAfter(@Param("time") Instant time);
    
    @Query("SELECT COUNT(DISTINCT t.user.id) FROM Trade t")
    long countDistinctTraders();
}
