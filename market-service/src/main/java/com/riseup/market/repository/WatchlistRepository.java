package com.riseup.market.repository;

import com.riseup.market.entity.Watchlist;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface WatchlistRepository extends JpaRepository<Watchlist, Long> {

    boolean existsByUserIdAndStockId(UUID userId, Long stockId);

    Page<Watchlist> findByUserId(UUID userId, Pageable pageable);

    List<Watchlist> findByUserId(UUID userId);

    void deleteByUserIdAndStockId(UUID userId, Long stockId);

    long countByUserId(UUID userId);
}
