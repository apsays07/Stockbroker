package com.riseup.trade.matching;

import com.riseup.trade.entity.OrderSnapshot;
import com.riseup.trade.entity.enums.OrderBookStatus;
import com.riseup.trade.entity.enums.TransactionType;
import com.riseup.trade.repository.OrderSnapshotRepository;
import io.micrometer.core.instrument.Gauge;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Central matching engine coordinator.
 * Maintains a ConcurrentHashMap of symbol-isolated OrderBooks.
 * Warm-up loads all OPEN/PARTIALLY_FILLED orders from the database on startup
 * before Kafka consumers are allowed to process new events.
 */
@Component
@Slf4j
public class MatchingEngine {

    private final ConcurrentHashMap<String, OrderBook> orderBooks = new ConcurrentHashMap<>();
    private final OrderSnapshotRepository orderSnapshotRepository;
    private final MeterRegistry meterRegistry;
    private final AtomicBoolean warmedUp = new AtomicBoolean(false);
    private final Timer warmUpTimer;

    @Value("${app.matching.warm-up-on-startup:true}")
    private boolean warmUpOnStartup;

    public MatchingEngine(OrderSnapshotRepository orderSnapshotRepository, MeterRegistry meterRegistry) {
        this.orderSnapshotRepository = orderSnapshotRepository;
        this.meterRegistry = meterRegistry;
        this.warmUpTimer = meterRegistry.timer("trade_warm_up_duration_seconds");

        Gauge.builder("trade_book_depth", orderBooks, books ->
                books.values().stream().mapToInt(OrderBook::totalDepth).sum()
        ).register(meterRegistry);

        Gauge.builder("trade_active_orders", orderBooks, books ->
                books.values().stream().mapToInt(OrderBook::totalDepth).sum()
        ).register(meterRegistry);
    }

    @PostConstruct
    public void init() {
        if (warmUpOnStartup) {
            warmUp();
        }
    }

    /**
     * Loads all active orders from trade_db and rebuilds in-memory priority queues.
     * Kafka consumers should be paused until this completes.
     */
    public void warmUp() {
        warmUpTimer.record(() -> {
            log.info("MatchingEngine: starting warm-up...");

            List<OrderSnapshot> activeOrders = orderSnapshotRepository.findByBookStatusIn(
                    List.of(OrderBookStatus.OPEN, OrderBookStatus.EXECUTABLE, OrderBookStatus.PARTIALLY_FILLED)
            );

            for (OrderSnapshot snapshot : activeOrders) {
                BookEntry entry = toBookEntry(snapshot);
                OrderBook book = getOrCreateBook(snapshot.getSymbol());
                book.lock();
                try {
                    if (snapshot.getTransactionType() == TransactionType.BUY) {
                        book.addBid(entry);
                    } else {
                        book.addAsk(entry);
                    }
                } finally {
                    book.unlock();
                }
            }

            warmedUp.set(true);
            log.info("MatchingEngine: warm-up complete. Loaded {} active orders across {} symbols.",
                    activeOrders.size(), orderBooks.size());
        });
    }

    /**
     * Rebuilds a single symbol's order book from the database.
     * Used for per-symbol worker thread crash recovery.
     */
    public void rebuildSymbolBook(String symbol) {
        log.info("MatchingEngine: rebuilding order book for symbol={}", symbol);
        OrderBook newBook = new OrderBook(symbol);

        List<OrderSnapshot> symbolOrders = orderSnapshotRepository.findBySymbolAndBookStatusIn(
                symbol, List.of(OrderBookStatus.OPEN, OrderBookStatus.EXECUTABLE, OrderBookStatus.PARTIALLY_FILLED)
        );

        for (OrderSnapshot snapshot : symbolOrders) {
            BookEntry entry = toBookEntry(snapshot);
            if (snapshot.getTransactionType() == TransactionType.BUY) {
                newBook.addBid(entry);
            } else {
                newBook.addAsk(entry);
            }
        }

        orderBooks.put(symbol, newBook);
        log.info("MatchingEngine: rebuilt order book for symbol={}. Orders loaded: {}", symbol, symbolOrders.size());
    }

    public OrderBook getOrCreateBook(String symbol) {
        return orderBooks.computeIfAbsent(symbol, OrderBook::new);
    }

    public OrderBook getBook(String symbol) {
        return orderBooks.get(symbol);
    }

    public boolean isWarmedUp() {
        return warmedUp.get();
    }

    /**
     * Submits an order to the appropriate symbol book.
     * New orders start as OPEN (waiting for reservation confirmation).
     */
    public void submitOrder(OrderSnapshot snapshot) {
        BookEntry entry = toBookEntry(snapshot);
        OrderBook book = getOrCreateBook(snapshot.getSymbol());
        book.lock();
        try {
            if (snapshot.getTransactionType() == TransactionType.BUY) {
                book.addBid(entry);
            } else {
                book.addAsk(entry);
            }
            log.debug("Order submitted to book: symbol={}, ref={}, side={}, status={}",
                    snapshot.getSymbol(), snapshot.getOrderReference(),
                    snapshot.getTransactionType(), snapshot.getBookStatus());
        } finally {
            book.unlock();
        }
    }

    /**
     * Marks an OPEN order as EXECUTABLE after reservation confirmation,
     * then triggers matching on that symbol's book.
     *
     * @return list of match results, or empty if no matches
     */
    public List<MatchResult> markExecutableAndMatch(String symbol, String orderReference) {
        OrderBook book = getBook(symbol);
        if (book == null) {
            log.warn("No order book found for symbol={} when marking executable ref={}", symbol, orderReference);
            return List.of();
        }

        book.lock();
        try {
            boolean marked = book.markExecutable(orderReference);
            if (!marked) {
                log.warn("Could not mark order ref={} as EXECUTABLE in symbol={}", orderReference, symbol);
                return List.of();
            }
            log.info("Order ref={} marked EXECUTABLE in symbol={}, triggering match...", orderReference, symbol);
            return book.tryMatch();
        } finally {
            book.unlock();
        }
    }

    /**
     * Cancels an order by removing it from the book.
     */
    public boolean cancelOrder(String symbol, String orderReference) {
        OrderBook book = getBook(symbol);
        if (book == null) return false;

        book.lock();
        try {
            return book.removeByOrderReference(orderReference);
        } finally {
            book.unlock();
        }
    }

    private BookEntry toBookEntry(OrderSnapshot snapshot) {
        return BookEntry.builder()
                .orderSnapshotId(snapshot.getId())
                .orderReference(snapshot.getOrderReference())
                .symbol(snapshot.getSymbol())
                .side(snapshot.getTransactionType())
                .limitPrice(snapshot.getLimitPrice() != null ? snapshot.getLimitPrice() : snapshot.getTotalAmount())
                .remainingQuantity(snapshot.getRemainingQuantity())
                .serverTimestamp(snapshot.getServerTimestamp())
                .status(snapshot.getBookStatus())
                .build();
    }
}
