package com.riseup.trade.repository;

import com.riseup.trade.entity.TradeExecution;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface TradeExecutionRepository extends JpaRepository<TradeExecution, Long> {
    Optional<TradeExecution> findByTransactionReference(String transactionReference);
    Page<TradeExecution> findBySymbol(String symbol, Pageable pageable);
    Page<TradeExecution> findAllByOrderByCreatedAtDesc(Pageable pageable);
}
