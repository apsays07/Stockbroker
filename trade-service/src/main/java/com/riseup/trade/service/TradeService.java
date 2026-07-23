package com.riseup.trade.service;

import com.riseup.backend.kafka.event.OrderCancelledEvent;
import com.riseup.backend.kafka.event.OrderCreatedEvent;
import com.riseup.trade.dto.TradeExecutionResponse;
import com.riseup.trade.dto.TradeHistoryResponse;
import com.riseup.trade.matching.MatchResult;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.UUID;

public interface TradeService {
    
    /**
     * Called when an OrderCreatedEvent is received.
     * Replicates order state locally into order_snapshots in OPEN status and submits it to the OrderBook.
     */
    void processOrderCreated(OrderCreatedEvent event);

    /**
     * Called when FundsReservedEvent (BUY) or SharesReservedEvent (SELL) is received.
     * Marks the order EXECUTABLE in the matching engine and attempts execution.
     */
    void processAssetReserved(String orderReference, String symbol);

    /**
     * Processes match results returned by the matching engine.
     * Persists TradeExecution, TradeMatch, ExecutionLeg records, updates OrderSnapshots,
     * and writes TradeExecutedEvent to the outbox table.
     */
    void processMatchResults(String symbol, List<MatchResult> matchResults);

    /**
     * Processes order cancellation requests.
     */
    void processOrderCancelled(OrderCancelledEvent event);

    /**
     * Fetches a trade execution by its transaction reference.
     */
    TradeExecutionResponse getTradeByReference(String transactionReference);

    /**
     * Fetches trade execution history for a given user.
     */
    List<TradeHistoryResponse> getTradeHistoryForUser(UUID userId);

    /**
     * Fetches paginated trade history across all executions.
     */
    Page<TradeExecutionResponse> getPaginatedTrades(Pageable pageable);
}
