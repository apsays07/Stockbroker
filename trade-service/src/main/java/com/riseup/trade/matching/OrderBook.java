package com.riseup.trade.matching;

import com.riseup.trade.entity.enums.OrderBookStatus;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.PriorityQueue;
import java.util.concurrent.locks.ReentrantLock;

/**
 * Symbol-isolated order book maintaining two priority queues for bids and asks.
 * Thread-safety is managed via a ReentrantLock used by the owning worker thread.
 *
 * Bids (Buy Queue): Limit Price Descending, then Timestamp Ascending (FIFO within same price).
 * Asks (Sell Queue): Limit Price Ascending, then Timestamp Ascending (FIFO within same price).
 */
@Slf4j
public class OrderBook {

    private final String symbol;
    private final ReentrantLock lock = new ReentrantLock();

    /** Buy orders: highest price first, then earliest timestamp first. */
    private final PriorityQueue<BookEntry> bids = new PriorityQueue<>(
            Comparator.comparing(BookEntry::getLimitPrice).reversed()
                    .thenComparing(BookEntry::getServerTimestamp)
    );

    /** Sell orders: lowest price first, then earliest timestamp first. */
    private final PriorityQueue<BookEntry> asks = new PriorityQueue<>(
            Comparator.comparing(BookEntry::getLimitPrice)
                    .thenComparing(BookEntry::getServerTimestamp)
    );

    public OrderBook(String symbol) {
        this.symbol = symbol;
    }

    public String getSymbol() {
        return symbol;
    }

    public void lock() {
        lock.lock();
    }

    public void unlock() {
        lock.unlock();
    }

    public void addBid(BookEntry entry) {
        bids.offer(entry);
    }

    public void addAsk(BookEntry entry) {
        asks.offer(entry);
    }

    public BookEntry peekBestBid() {
        return bids.peek();
    }

    public BookEntry peekBestAsk() {
        return asks.peek();
    }

    public BookEntry pollBestBid() {
        return bids.poll();
    }

    public BookEntry pollBestAsk() {
        return asks.poll();
    }

    public int bidDepth() {
        return bids.size();
    }

    public int askDepth() {
        return asks.size();
    }

    public int totalDepth() {
        return bids.size() + asks.size();
    }

    /**
     * Attempts to match executable bids against executable asks.
     * A match occurs when the best bid price >= best ask price and both entries are EXECUTABLE.
     *
     * @return list of matched pairs (bid, ask, matched quantity)
     */
    public List<MatchResult> tryMatch() {
        List<MatchResult> results = new ArrayList<>();

        while (!bids.isEmpty() && !asks.isEmpty()) {
            BookEntry bestBid = skipNonExecutable(bids);
            BookEntry bestAsk = skipNonExecutable(asks);

            if (bestBid == null || bestAsk == null) {
                break;
            }

            // Match condition: bid price >= ask price
            if (bestBid.getLimitPrice().compareTo(bestAsk.getLimitPrice()) < 0) {
                break;
            }

            int matchedQty = Math.min(bestBid.getRemainingQuantity(), bestAsk.getRemainingQuantity());
            // Execution price is the earlier order's limit price (price-time priority)
            var executionPrice = bestAsk.getServerTimestamp().isBefore(bestBid.getServerTimestamp())
                    ? bestAsk.getLimitPrice()
                    : bestBid.getLimitPrice();

            bestBid.setRemainingQuantity(bestBid.getRemainingQuantity() - matchedQty);
            bestAsk.setRemainingQuantity(bestAsk.getRemainingQuantity() - matchedQty);

            if (bestBid.getRemainingQuantity() == 0) {
                bestBid.setStatus(OrderBookStatus.FILLED);
                bids.poll();
            } else {
                bestBid.setStatus(OrderBookStatus.PARTIALLY_FILLED);
            }

            if (bestAsk.getRemainingQuantity() == 0) {
                bestAsk.setStatus(OrderBookStatus.FILLED);
                asks.poll();
            } else {
                bestAsk.setStatus(OrderBookStatus.PARTIALLY_FILLED);
            }

            results.add(MatchResult.builder()
                    .bidEntry(bestBid)
                    .askEntry(bestAsk)
                    .matchedQuantity(matchedQty)
                    .executionPrice(executionPrice)
                    .build());

            log.info("MATCH [{}]: BUY {} x SELL {} qty={} price={}",
                    symbol, bestBid.getOrderReference(), bestAsk.getOrderReference(),
                    matchedQty, executionPrice);
        }

        return results;
    }

    /**
     * Skips non-executable entries at the head of the queue.
     * Returns the first executable entry, or null if none remain.
     */
    private BookEntry skipNonExecutable(PriorityQueue<BookEntry> queue) {
        while (!queue.isEmpty()) {
            BookEntry head = queue.peek();
            if (head.getStatus() == OrderBookStatus.FILLED || head.getStatus() == OrderBookStatus.CANCELLED) {
                queue.poll();
                continue;
            }
            if (!head.isExecutable()) {
                return null; // Head is OPEN (waiting for reservation) — stop
            }
            return head;
        }
        return null;
    }

    /** Removes an order from the book by order reference (for cancellations). */
    public boolean removeByOrderReference(String orderReference) {
        boolean removed = bids.removeIf(e -> e.getOrderReference().equals(orderReference));
        if (!removed) {
            removed = asks.removeIf(e -> e.getOrderReference().equals(orderReference));
        }
        return removed;
    }

    /** Marks an OPEN order as EXECUTABLE (funds/shares reserved). */
    public boolean markExecutable(String orderReference) {
        for (BookEntry entry : bids) {
            if (entry.getOrderReference().equals(orderReference) && entry.getStatus() == OrderBookStatus.OPEN) {
                entry.setStatus(OrderBookStatus.EXECUTABLE);
                return true;
            }
        }
        for (BookEntry entry : asks) {
            if (entry.getOrderReference().equals(orderReference) && entry.getStatus() == OrderBookStatus.OPEN) {
                entry.setStatus(OrderBookStatus.EXECUTABLE);
                return true;
            }
        }
        return false;
    }
}
