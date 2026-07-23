package com.riseup.trade.service;

import com.riseup.backend.kafka.event.OrderCreatedEvent;
import com.riseup.trade.entity.*;
import com.riseup.trade.entity.enums.OrderBookStatus;
import com.riseup.trade.entity.enums.OrderType;
import com.riseup.trade.entity.enums.TradeStatus;
import com.riseup.trade.entity.enums.TransactionType;
import com.riseup.trade.matching.BookEntry;
import com.riseup.trade.matching.MatchResult;
import com.riseup.trade.matching.MatchingEngine;
import com.riseup.trade.repository.*;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TradeServiceTests {

    @Mock private OrderSnapshotRepository orderSnapshotRepository;
    @Mock private TradeExecutionRepository tradeExecutionRepository;
    @Mock private TradeMatchRepository tradeMatchRepository;
    @Mock private ExecutionLegRepository executionLegRepository;
    @Mock private TradeExecutionLogRepository tradeExecutionLogRepository;
    @Mock private UserRepository userRepository;
    @Mock private MatchingEngine matchingEngine;
    @Mock private ChargeCalculator chargeCalculator;
    @Mock private ExecutionValidator executionValidator;
    @Mock private OutboxService outboxService;

    private TradeServiceImpl tradeService;

    @BeforeEach
    void setUp() {
        tradeService = new TradeServiceImpl(
                orderSnapshotRepository,
                tradeExecutionRepository,
                tradeMatchRepository,
                executionLegRepository,
                tradeExecutionLogRepository,
                userRepository,
                matchingEngine,
                chargeCalculator,
                executionValidator,
                outboxService,
                new SimpleMeterRegistry()
        );
    }

    @Test
    @DisplayName("Should process OrderCreatedEvent and submit order to matching engine")
    void testProcessOrderCreated() {
        UUID userId = UUID.randomUUID();
        OrderCreatedEvent event = OrderCreatedEvent.builder()
                .eventId("EVT-100")
                .orderId(1L)
                .orderReference("ORD-100")
                .userId(userId)
                .symbol("TCS")
                .quantity(10)
                .price(new BigDecimal("3500.00"))
                .orderType("LIMIT")
                .direction("BUY")
                .totalAmount(new BigDecimal("35000.00"))
                .build();

        when(orderSnapshotRepository.findByOrderReference("ORD-100")).thenReturn(Optional.empty());
        when(orderSnapshotRepository.save(any(OrderSnapshot.class))).thenAnswer(i -> i.getArgument(0));

        tradeService.processOrderCreated(event);

        verify(executionValidator).validateOrderForBook(any(OrderSnapshot.class));
        verify(orderSnapshotRepository).save(any(OrderSnapshot.class));
        verify(matchingEngine).submitOrder(any(OrderSnapshot.class));
    }

    @Test
    @DisplayName("Should process match results, persist executions/matches/legs, and save Outbox event")
    void testProcessMatchResults() {
        UUID buyUser = UUID.randomUUID();
        UUID sellUser = UUID.randomUUID();

        OrderSnapshot buySnapshot = OrderSnapshot.builder()
                .id(1L)
                .orderId(10L)
                .orderReference("ORD-BUY-10")
                .userId(buyUser)
                .symbol("TCS")
                .transactionType(TransactionType.BUY)
                .quantity(5)
                .remainingQuantity(5)
                .bookStatus(OrderBookStatus.EXECUTABLE)
                .build();

        OrderSnapshot sellSnapshot = OrderSnapshot.builder()
                .id(2L)
                .orderId(20L)
                .orderReference("ORD-SELL-20")
                .userId(sellUser)
                .symbol("TCS")
                .transactionType(TransactionType.SELL)
                .quantity(5)
                .remainingQuantity(5)
                .bookStatus(OrderBookStatus.EXECUTABLE)
                .build();

        BookEntry bid = BookEntry.builder()
                .orderSnapshotId(1L)
                .orderReference("ORD-BUY-10")
                .remainingQuantity(0)
                .status(OrderBookStatus.FILLED)
                .build();

        BookEntry ask = BookEntry.builder()
                .orderSnapshotId(2L)
                .orderReference("ORD-SELL-20")
                .remainingQuantity(0)
                .status(OrderBookStatus.FILLED)
                .build();

        MatchResult matchResult = MatchResult.builder()
                .bidEntry(bid)
                .askEntry(ask)
                .matchedQuantity(5)
                .executionPrice(new BigDecimal("3500.00"))
                .build();

        when(chargeCalculator.calculateBrokerage(any())).thenReturn(new BigDecimal("8.75"));
        when(chargeCalculator.calculateTax(any())).thenReturn(new BigDecimal("1.75"));
        when(tradeExecutionRepository.save(any(TradeExecution.class))).thenAnswer(i -> {
            TradeExecution e = i.getArgument(0);
            e.setId(100L);
            return e;
        });
        when(orderSnapshotRepository.findById(1L)).thenReturn(Optional.of(buySnapshot));
        when(orderSnapshotRepository.findById(2L)).thenReturn(Optional.of(sellSnapshot));
        when(tradeMatchRepository.save(any(TradeMatch.class))).thenAnswer(i -> {
            TradeMatch m = i.getArgument(0);
            m.setId(200L);
            return m;
        });

        tradeService.processMatchResults("TCS", List.of(matchResult));

        verify(tradeExecutionRepository).save(any(TradeExecution.class));
        verify(tradeMatchRepository).save(any(TradeMatch.class));
        verify(executionLegRepository, times(2)).save(any(ExecutionLeg.class));
        verify(tradeExecutionLogRepository).save(any(TradeExecutionLog.class));
        verify(outboxService).saveEvent(any(), eq("TradeExecution"), eq("100"));
    }
}
