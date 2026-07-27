package com.riseup.trade.matching;

import com.riseup.trade.entity.OrderSnapshot;
import com.riseup.trade.entity.enums.OrderBookStatus;
import com.riseup.trade.entity.enums.OrderType;
import com.riseup.trade.entity.enums.TransactionType;
import com.riseup.trade.repository.OrderSnapshotRepository;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class MatchingEngineTests {

    @Mock
    private OrderSnapshotRepository orderSnapshotRepository;

    private MatchingEngine matchingEngine;

    @BeforeEach
    void setUp() {
        matchingEngine = new MatchingEngine(orderSnapshotRepository, new SimpleMeterRegistry());
    }

    @Test
    @DisplayName("Should submit orders in OPEN status and prevent matching until EXECUTABLE")
    void testOpenVsExecutableStateGating() {
        OrderSnapshot buySnapshot = OrderSnapshot.builder()
                .id(1L)
                .orderId(101L)
                .orderReference("ORD-BUY-001")
                .userId(java.util.UUID.randomUUID())
                .symbol("TCS")
                .orderType(OrderType.LIMIT)
                .transactionType(TransactionType.BUY)
                .quantity(10)
                .limitPrice(new BigDecimal("3500.00"))
                .totalAmount(new BigDecimal("35000.00"))
                .bookStatus(OrderBookStatus.OPEN)
                .remainingQuantity(10)
                .serverTimestamp(Instant.now())
                .build();

        OrderSnapshot sellSnapshot = OrderSnapshot.builder()
                .id(2L)
                .orderId(102L)
                .orderReference("ORD-SELL-001")
                .userId(java.util.UUID.randomUUID())
                .symbol("TCS")
                .orderType(OrderType.LIMIT)
                .transactionType(TransactionType.SELL)
                .quantity(10)
                .limitPrice(new BigDecimal("3450.00"))
                .totalAmount(new BigDecimal("34500.00"))
                .bookStatus(OrderBookStatus.OPEN)
                .remainingQuantity(10)
                .serverTimestamp(Instant.now())
                .build();

        matchingEngine.submitOrder(buySnapshot);
        matchingEngine.submitOrder(sellSnapshot);

        OrderBook book = matchingEngine.getBook("TCS");
        assertNotNull(book);
        assertEquals(1, book.bidDepth());
        assertEquals(1, book.askDepth());

        // Attempting to match OPEN orders should yield no matches (not EXECUTABLE yet)
        book.lock();
        try {
            List<MatchResult> results = book.tryMatch();
            assertTrue(results.isEmpty(), "OPEN orders must not be matchable");
        } finally {
            book.unlock();
        }

        // Mark BUY order EXECUTABLE (funds reserved)
        boolean buyMarked = book.markExecutable("ORD-BUY-001");
        assertTrue(buyMarked);

        // Still no match because SELL is still OPEN (waiting for shares)
        book.lock();
        try {
            List<MatchResult> results = book.tryMatch();
            assertTrue(results.isEmpty(), "Match should not occur when SELL is still OPEN");
        } finally {
            book.unlock();
        }

        // Mark SELL order EXECUTABLE (shares reserved) and trigger match
        List<MatchResult> matchResults = matchingEngine.markExecutableAndMatch("TCS", "ORD-SELL-001");
        assertEquals(1, matchResults.size(), "Should execute match once both are EXECUTABLE");
        assertEquals(10, matchResults.get(0).getMatchedQuantity());
        assertEquals(new BigDecimal("3500.00"), matchResults.get(0).getExecutionPrice());
    }

    @Test
    @DisplayName("Should execute Price-Time Priority FIFO matching correctly")
    void testPriceTimePriorityFIFO() {
        Instant now = Instant.now();

        // Sell order 1: Price 100.00, Time T1
        OrderSnapshot sell1 = OrderSnapshot.builder()
                .id(1L)
                .orderId(1L)
                .orderReference("SELL-100-T1")
                .userId(java.util.UUID.randomUUID())
                .symbol("INFY")
                .orderType(OrderType.LIMIT)
                .transactionType(TransactionType.SELL)
                .quantity(5)
                .limitPrice(new BigDecimal("100.00"))
                .totalAmount(new BigDecimal("500.00"))
                .bookStatus(OrderBookStatus.OPEN)
                .remainingQuantity(5)
                .serverTimestamp(now)
                .build();

        // Sell order 2: Price 98.00, Time T2 (Lower price = higher priority for SELL)
        OrderSnapshot sell2 = OrderSnapshot.builder()
                .id(2L)
                .orderId(2L)
                .orderReference("SELL-98-T2")
                .userId(java.util.UUID.randomUUID())
                .symbol("INFY")
                .orderType(OrderType.LIMIT)
                .transactionType(TransactionType.SELL)
                .quantity(5)
                .limitPrice(new BigDecimal("98.00"))
                .totalAmount(new BigDecimal("490.00"))
                .bookStatus(OrderBookStatus.OPEN)
                .remainingQuantity(5)
                .serverTimestamp(now.plusMillis(100))
                .build();

        // Buy order: Price 105.00, Qty 5
        OrderSnapshot buy = OrderSnapshot.builder()
                .id(3L)
                .orderId(3L)
                .orderReference("BUY-105")
                .userId(java.util.UUID.randomUUID())
                .symbol("INFY")
                .orderType(OrderType.LIMIT)
                .transactionType(TransactionType.BUY)
                .quantity(5)
                .limitPrice(new BigDecimal("105.00"))
                .totalAmount(new BigDecimal("525.00"))
                .bookStatus(OrderBookStatus.OPEN)
                .remainingQuantity(5)
                .serverTimestamp(now.plusMillis(200))
                .build();

        matchingEngine.submitOrder(sell1);
        matchingEngine.submitOrder(sell2);
        matchingEngine.submitOrder(buy);

        OrderBook book = matchingEngine.getBook("INFY");
        book.markExecutable("SELL-100-T1");
        book.markExecutable("SELL-98-T2");

        List<MatchResult> matches = matchingEngine.markExecutableAndMatch("INFY", "BUY-105");
        assertEquals(1, matches.size());

        // Best ask should be SELL-98-T2 because 98.00 < 100.00
        assertEquals("SELL-98-T2", matches.get(0).getAskEntry().getOrderReference());
        assertEquals(new BigDecimal("98.00"), matches.get(0).getExecutionPrice());
    }

    @Test
    @DisplayName("Should handle partial fills and update remaining quantities")
    void testPartialFills() {
        OrderSnapshot buy = OrderSnapshot.builder()
                .id(1L)
                .orderId(10L)
                .orderReference("BUY-LARGE")
                .userId(java.util.UUID.randomUUID())
                .symbol("RELIANCE")
                .orderType(OrderType.LIMIT)
                .transactionType(TransactionType.BUY)
                .quantity(100)
                .limitPrice(new BigDecimal("2500.00"))
                .totalAmount(new BigDecimal("250000.00"))
                .bookStatus(OrderBookStatus.OPEN)
                .remainingQuantity(100)
                .serverTimestamp(Instant.now())
                .build();

        OrderSnapshot sell = OrderSnapshot.builder()
                .id(2L)
                .orderId(20L)
                .orderReference("SELL-SMALL")
                .userId(java.util.UUID.randomUUID())
                .symbol("RELIANCE")
                .orderType(OrderType.LIMIT)
                .transactionType(TransactionType.SELL)
                .quantity(40)
                .limitPrice(new BigDecimal("2490.00"))
                .totalAmount(new BigDecimal("99600.00"))
                .bookStatus(OrderBookStatus.OPEN)
                .remainingQuantity(40)
                .serverTimestamp(Instant.now())
                .build();

        matchingEngine.submitOrder(buy);
        matchingEngine.submitOrder(sell);

        OrderBook book = matchingEngine.getBook("RELIANCE");
        book.markExecutable("BUY-LARGE");
        List<MatchResult> matches = matchingEngine.markExecutableAndMatch("RELIANCE", "SELL-SMALL");

        assertEquals(1, matches.size());
        MatchResult match = matches.get(0);

        assertEquals(40, match.getMatchedQuantity());
        assertEquals(60, match.getBidEntry().getRemainingQuantity());
        assertEquals(OrderBookStatus.PARTIALLY_FILLED, match.getBidEntry().getStatus());
        assertEquals(0, match.getAskEntry().getRemainingQuantity());
        assertEquals(OrderBookStatus.FILLED, match.getAskEntry().getStatus());
    }
}
