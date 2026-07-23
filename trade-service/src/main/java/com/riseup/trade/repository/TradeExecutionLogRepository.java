package com.riseup.trade.repository;

import com.riseup.trade.entity.TradeExecutionLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TradeExecutionLogRepository extends JpaRepository<TradeExecutionLog, Long> {
}
