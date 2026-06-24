package com.riseup.backend.marketdata.repository;

import com.riseup.backend.marketdata.domain.StockPriceHistory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface StockPriceHistoryRepository extends JpaRepository<StockPriceHistory, Long> {
    List<StockPriceHistory> findTop100ByStockIdOrderByRecordedAtDesc(Long stockId);
    Page<StockPriceHistory> findByStockId(Long stockId, Pageable pageable);
}
