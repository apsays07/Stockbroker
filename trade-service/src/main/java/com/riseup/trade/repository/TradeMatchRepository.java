package com.riseup.trade.repository;

import com.riseup.trade.entity.TradeMatch;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TradeMatchRepository extends JpaRepository<TradeMatch, Long> {
    List<TradeMatch> findByTradeExecutionId(Long tradeExecutionId);
}
