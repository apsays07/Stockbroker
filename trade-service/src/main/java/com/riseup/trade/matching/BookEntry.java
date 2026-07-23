package com.riseup.trade.matching;

import com.riseup.trade.entity.enums.OrderBookStatus;
import com.riseup.trade.entity.enums.TransactionType;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * Represents an order entry inside the matching engine's priority queue.
 * Uses server-generated timestamps for FIFO ordering to prevent clock-skew.
 */
@Data
@Builder
public class BookEntry {
    private Long orderSnapshotId;
    private String orderReference;
    private String symbol;
    private TransactionType side;
    private BigDecimal limitPrice;
    private int remainingQuantity;
    private Instant serverTimestamp;
    private OrderBookStatus status;

    /** Returns true if this entry has been confirmed eligible for matching. */
    public boolean isExecutable() {
        return status == OrderBookStatus.EXECUTABLE || status == OrderBookStatus.PARTIALLY_FILLED;
    }
}
