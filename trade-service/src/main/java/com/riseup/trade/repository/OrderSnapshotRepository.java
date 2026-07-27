package com.riseup.trade.repository;

import com.riseup.trade.entity.OrderSnapshot;
import com.riseup.trade.entity.enums.OrderBookStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface OrderSnapshotRepository extends JpaRepository<OrderSnapshot, Long> {
    Optional<OrderSnapshot> findByOrderReference(String orderReference);
    Optional<OrderSnapshot> findByOrderId(Long orderId);
    List<OrderSnapshot> findByBookStatusIn(List<OrderBookStatus> statuses);
    List<OrderSnapshot> findBySymbolAndBookStatusIn(String symbol, List<OrderBookStatus> statuses);
    List<OrderSnapshot> findByUserId(UUID userId);
}
