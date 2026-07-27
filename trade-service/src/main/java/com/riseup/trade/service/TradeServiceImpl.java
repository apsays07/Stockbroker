package com.riseup.trade.service;

import com.riseup.backend.kafka.event.OrderCancelledEvent;
import com.riseup.backend.kafka.event.OrderCreatedEvent;
import com.riseup.backend.kafka.event.TradeExecutedEvent;
import com.riseup.trade.dto.TradeExecutionResponse;
import com.riseup.trade.dto.TradeHistoryResponse;
import com.riseup.trade.entity.*;
import com.riseup.trade.entity.enums.OrderBookStatus;
import com.riseup.trade.entity.enums.OrderType;
import com.riseup.trade.entity.enums.TradeStatus;
import com.riseup.trade.entity.enums.TransactionType;
import com.riseup.trade.exception.TradeNotFoundException;
import com.riseup.trade.matching.BookEntry;
import com.riseup.trade.matching.MatchResult;
import com.riseup.trade.matching.MatchingEngine;
import com.riseup.trade.repository.*;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
@Slf4j
public class TradeServiceImpl implements TradeService {

    private final OrderSnapshotRepository orderSnapshotRepository;
    private final TradeExecutionRepository tradeExecutionRepository;
    private final TradeMatchRepository tradeMatchRepository;
    private final ExecutionLegRepository executionLegRepository;
    private final TradeExecutionLogRepository tradeExecutionLogRepository;
    private final UserRepository userRepository;
    private final MatchingEngine matchingEngine;
    private final ChargeCalculator chargeCalculator;
    private final ExecutionValidator executionValidator;
    private final OutboxService outboxService;

    private final Counter ordersProcessedCounter;
    private final Counter matchesCounter;
    private final Counter partialFillCounter;
    private final Timer matchLatencyTimer;

    public TradeServiceImpl(
            OrderSnapshotRepository orderSnapshotRepository,
            TradeExecutionRepository tradeExecutionRepository,
            TradeMatchRepository tradeMatchRepository,
            ExecutionLegRepository executionLegRepository,
            TradeExecutionLogRepository tradeExecutionLogRepository,
            UserRepository userRepository,
            MatchingEngine matchingEngine,
            ChargeCalculator chargeCalculator,
            ExecutionValidator executionValidator,
            OutboxService outboxService,
            MeterRegistry meterRegistry) {
        this.orderSnapshotRepository = orderSnapshotRepository;
        this.tradeExecutionRepository = tradeExecutionRepository;
        this.tradeMatchRepository = tradeMatchRepository;
        this.executionLegRepository = executionLegRepository;
        this.tradeExecutionLogRepository = tradeExecutionLogRepository;
        this.userRepository = userRepository;
        this.matchingEngine = matchingEngine;
        this.chargeCalculator = chargeCalculator;
        this.executionValidator = executionValidator;
        this.outboxService = outboxService;

        this.ordersProcessedCounter = meterRegistry.counter("trade_orders_processed_total");
        this.matchesCounter = meterRegistry.counter("trade_matches_total");
        this.partialFillCounter = meterRegistry.counter("trade_partial_fill_total");
        this.matchLatencyTimer = meterRegistry.timer("trade_match_latency_seconds");
    }

    @Override
    public void processOrderCreated(OrderCreatedEvent event) {
        log.info("TradeService: processing OrderCreatedEvent ref={}, symbol={}, type={}, direction={}",
                event.getOrderReference(), event.getSymbol(), event.getOrderType(), event.getDirection());

        // Idempotency check on order_snapshots
        if (orderSnapshotRepository.findByOrderReference(event.getOrderReference()).isPresent()) {
            log.warn("Order snapshot already exists for ref={}, skipping", event.getOrderReference());
            return;
        }

        TransactionType side = TransactionType.valueOf(event.getDirection().toUpperCase());
        OrderType orderType = OrderType.valueOf(event.getOrderType().toUpperCase());

        OrderSnapshot snapshot = OrderSnapshot.builder()
                .orderId(event.getOrderId())
                .orderReference(event.getOrderReference())
                .userId(event.getUserId())
                .symbol(event.getSymbol())
                .orderType(orderType)
                .transactionType(side)
                .quantity(event.getQuantity())
                .limitPrice(event.getPrice())
                .totalAmount(event.getTotalAmount())
                .bookStatus(OrderBookStatus.OPEN)
                .remainingQuantity(event.getQuantity())
                .serverTimestamp(Instant.now())
                .build();

        executionValidator.validateOrderForBook(snapshot);
        OrderSnapshot savedSnapshot = orderSnapshotRepository.save(snapshot);

        // Submit to matching engine order book (starts in OPEN status, waiting for reservation)
        matchingEngine.submitOrder(savedSnapshot);
        ordersProcessedCounter.increment();
    }

    @Override
    public void processAssetReserved(String orderReference, String symbol) {
        log.info("TradeService: asset reserved for order ref={}, symbol={}. Marking EXECUTABLE...", orderReference, symbol);

        matchLatencyTimer.record(() -> {
            OrderSnapshot snapshot = orderSnapshotRepository.findByOrderReference(orderReference)
                    .orElse(null);

            if (snapshot == null) {
                log.warn("OrderSnapshot not found for ref={} when marking asset reserved", orderReference);
                return;
            }

            snapshot.setBookStatus(OrderBookStatus.EXECUTABLE);
            orderSnapshotRepository.save(snapshot);

            // Mark executable in order book priority queue and trigger matching loop
            List<MatchResult> matchResults = matchingEngine.markExecutableAndMatch(symbol, orderReference);

            if (!matchResults.isEmpty()) {
                processMatchResults(symbol, matchResults);
            }
        });
    }

    @Override
    public void processMatchResults(String symbol, List<MatchResult> matchResults) {
        log.info("TradeService: processing {} match results for symbol={}", matchResults.size(), symbol);

        for (MatchResult match : matchResults) {
            BookEntry bid = match.getBidEntry();
            BookEntry ask = match.getAskEntry();
            int matchedQty = match.getMatchedQuantity();
            BigDecimal execPrice = match.getExecutionPrice();
            BigDecimal totalAmount = execPrice.multiply(BigDecimal.valueOf(matchedQty));

            BigDecimal brokerage = chargeCalculator.calculateBrokerage(totalAmount);
            BigDecimal tax = chargeCalculator.calculateTax(totalAmount);

            String txnRef = "TRD-" + UUID.randomUUID().toString().substring(0, 18).toUpperCase();

            TradeExecution execution = TradeExecution.builder()
                    .transactionReference(txnRef)
                    .symbol(symbol)
                    .executionPrice(execPrice)
                    .quantity(matchedQty)
                    .totalAmount(totalAmount)
                    .brokerage(brokerage)
                    .tax(tax)
                    .status(TradeStatus.EXECUTED)
                    .build();

            TradeExecution savedExecution = tradeExecutionRepository.save(execution);

            // Fetch DB OrderSnapshots for persistence updates
            OrderSnapshot buySnapshot = orderSnapshotRepository.findById(bid.getOrderSnapshotId()).orElseThrow();
            OrderSnapshot sellSnapshot = orderSnapshotRepository.findById(ask.getOrderSnapshotId()).orElseThrow();

            buySnapshot.setRemainingQuantity(bid.getRemainingQuantity());
            buySnapshot.setBookStatus(bid.getStatus());
            orderSnapshotRepository.save(buySnapshot);

            sellSnapshot.setRemainingQuantity(ask.getRemainingQuantity());
            sellSnapshot.setBookStatus(ask.getStatus());
            orderSnapshotRepository.save(sellSnapshot);

            if (bid.getStatus() == OrderBookStatus.PARTIALLY_FILLED || ask.getStatus() == OrderBookStatus.PARTIALLY_FILLED) {
                partialFillCounter.increment();
            }

            // Create TradeMatch record
            TradeMatch tradeMatch = TradeMatch.builder()
                    .tradeExecution(savedExecution)
                    .matchedQuantity(matchedQty)
                    .matchedPrice(execPrice)
                    .build();
            TradeMatch savedMatch = tradeMatchRepository.save(tradeMatch);

            // Create ExecutionLeg for BUY side
            ExecutionLeg buyLeg = ExecutionLeg.builder()
                    .tradeMatch(savedMatch)
                    .orderSnapshot(buySnapshot)
                    .userId(buySnapshot.getUserId())
                    .side(TransactionType.BUY)
                    .filledQuantity(matchedQty)
                    .filledPrice(execPrice)
                    .build();
            executionLegRepository.save(buyLeg);

            // Create ExecutionLeg for SELL side
            ExecutionLeg sellLeg = ExecutionLeg.builder()
                    .tradeMatch(savedMatch)
                    .orderSnapshot(sellSnapshot)
                    .userId(sellSnapshot.getUserId())
                    .side(TransactionType.SELL)
                    .filledQuantity(matchedQty)
                    .filledPrice(execPrice)
                    .build();
            executionLegRepository.save(sellLeg);

            // Log execution audit
            TradeExecutionLog executionLog = TradeExecutionLog.builder()
                    .tradeExecution(savedExecution)
                    .orderReference(buySnapshot.getOrderReference())
                    .action("MATCH_EXECUTED")
                    .details(String.format("Matched BUY %s x SELL %s: Qty=%d, Price=%s",
                            buySnapshot.getOrderReference(), sellSnapshot.getOrderReference(), matchedQty, execPrice))
                    .build();
            tradeExecutionLogRepository.save(executionLog);

            // Publish TradeExecutedEvent to Outbox (Wallet Service will consume this to commit balances)
            TradeExecutedEvent tradeExecutedEvent = TradeExecutedEvent.builder()
                    .eventId(UUID.randomUUID().toString())
                    .eventType("trade.executed")
                    .orderId(buySnapshot.getOrderId())
                    .orderReference(buySnapshot.getOrderReference())
                    .symbol(symbol)
                    .quantity(matchedQty)
                    .executionPrice(execPrice)
                    .totalAmount(totalAmount)
                    .tradeReference(txnRef)
                    .correlationId(buySnapshot.getOrderReference())
                    .userId(buySnapshot.getUserId())
                    .build();

            outboxService.saveEvent(tradeExecutedEvent, "TradeExecution", savedExecution.getId().toString());
            matchesCounter.increment();

            log.info("Trade executed successfully: txnRef={}, symbol={}, qty={}, price={}",
                    txnRef, symbol, matchedQty, execPrice);
        }
    }

    @Override
    public void processOrderCancelled(OrderCancelledEvent event) {
        log.info("TradeService: processing OrderCancelledEvent for ref={}", event.getOrderReference());

        orderSnapshotRepository.findByOrderReference(event.getOrderReference()).ifPresent(snapshot -> {
            snapshot.setBookStatus(OrderBookStatus.CANCELLED);
            orderSnapshotRepository.save(snapshot);
            matchingEngine.cancelOrder(snapshot.getSymbol(), event.getOrderReference());
        });
    }

    @Override
    @Transactional(readOnly = true)
    public TradeExecutionResponse getTradeByReference(String transactionReference) {
        TradeExecution execution = tradeExecutionRepository.findByTransactionReference(transactionReference)
                .orElseThrow(() -> new TradeNotFoundException("Trade execution not found for ref: " + transactionReference));

        return toTradeExecutionResponse(execution);
    }

    @Override
    @Transactional(readOnly = true)
    public List<TradeHistoryResponse> getTradeHistoryForUser(UUID userId) {
        List<ExecutionLeg> legs = executionLegRepository.findByUserId(userId);

        return legs.stream().map(leg -> {
            TradeMatch match = leg.getTradeMatch();
            TradeExecution execution = match.getTradeExecution();
            return new TradeHistoryResponse(
                    execution.getId(),
                    execution.getTransactionReference(),
                    execution.getSymbol(),
                    leg.getSide().name(),
                    leg.getFilledPrice(),
                    leg.getFilledQuantity(),
                    leg.getFilledPrice().multiply(BigDecimal.valueOf(leg.getFilledQuantity())),
                    leg.getCreatedAt()
            );
        }).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Page<TradeExecutionResponse> getPaginatedTrades(Pageable pageable) {
        return tradeExecutionRepository.findAllByOrderByCreatedAtDesc(pageable)
                .map(this::toTradeExecutionResponse);
    }

    private TradeExecutionResponse toTradeExecutionResponse(TradeExecution execution) {
        return new TradeExecutionResponse(
                execution.getId(),
                execution.getTransactionReference(),
                execution.getSymbol(),
                execution.getExecutionPrice(),
                execution.getQuantity(),
                execution.getTotalAmount(),
                execution.getBrokerage(),
                execution.getTax(),
                execution.getStatus().name(),
                execution.getCreatedAt()
        );
    }
}
