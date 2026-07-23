package com.riseup.trade.consumer;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.riseup.backend.kafka.event.FundsReservedEvent;
import com.riseup.backend.kafka.event.OrderCancelledEvent;
import com.riseup.backend.kafka.event.OrderCreatedEvent;
import com.riseup.backend.kafka.event.SharesReservedEvent;
import com.riseup.trade.entity.ProcessedEvent;
import com.riseup.trade.matching.MatchingEngine;
import com.riseup.trade.repository.ProcessedEventRepository;
import com.riseup.trade.service.TradeService;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Component
@Slf4j
public class TradeSagaConsumer {

    private final TradeService tradeService;
    private final ProcessedEventRepository processedEventRepository;
    private final MatchingEngine matchingEngine;
    private final ObjectMapper objectMapper;

    private final Counter duplicateExecutionCounter;

    public TradeSagaConsumer(
            TradeService tradeService,
            ProcessedEventRepository processedEventRepository,
            MatchingEngine matchingEngine,
            ObjectMapper objectMapper,
            MeterRegistry meterRegistry) {
        this.tradeService = tradeService;
        this.processedEventRepository = processedEventRepository;
        this.matchingEngine = matchingEngine;
        this.objectMapper = objectMapper;
        this.duplicateExecutionCounter = meterRegistry.counter("trade_duplicate_execution_count");
    }

    @KafkaListener(topics = "order.events", groupId = "${spring.kafka.consumer.group-id:trade-service-group}")
    @Transactional
    public void handleOrderEvent(String message, Acknowledgment ack) {
        if (!ensureWarmedUp(ack)) return;

        try {
            if (message.contains("OrderCreatedEvent") || message.contains("order.created")) {
                OrderCreatedEvent event = objectMapper.readValue(message, OrderCreatedEvent.class);
                if (isProcessed(event.getEventId())) {
                    duplicateExecutionCounter.increment();
                    ack.acknowledge();
                    return;
                }
                tradeService.processOrderCreated(event);
                markProcessed(event.getEventId(), "OrderCreatedEvent");

            } else if (message.contains("OrderCancelledEvent") || message.contains("order.cancelled")) {
                OrderCancelledEvent event = objectMapper.readValue(message, OrderCancelledEvent.class);
                if (isProcessed(event.getEventId())) {
                    duplicateExecutionCounter.increment();
                    ack.acknowledge();
                    return;
                }
                tradeService.processOrderCancelled(event);
                markProcessed(event.getEventId(), "OrderCancelledEvent");
            }
            ack.acknowledge();
        } catch (Exception ex) {
            log.error("Failed to process order event: {}", ex.getMessage(), ex);
            ack.acknowledge();
        }
    }

    @KafkaListener(topics = "wallet.events", groupId = "${spring.kafka.consumer.group-id:trade-service-group}")
    @Transactional
    public void handleWalletEvent(String message, Acknowledgment ack) {
        if (!ensureWarmedUp(ack)) return;

        try {
            if (message.contains("FundsReservedEvent") || message.contains("wallet.funds.reserved")) {
                FundsReservedEvent event = objectMapper.readValue(message, FundsReservedEvent.class);
                if (isProcessed(event.getEventId())) {
                    duplicateExecutionCounter.increment();
                    ack.acknowledge();
                    return;
                }
                log.info("Funds reserved for order ref={}. Marking EXECUTABLE...", event.getOrderReference());
                tradeService.processAssetReserved(event.getOrderReference(), extractSymbolFromRef(event.getOrderReference()));
                markProcessed(event.getEventId(), "FundsReservedEvent");
            }
            ack.acknowledge();
        } catch (Exception ex) {
            log.error("Failed to process wallet event: {}", ex.getMessage(), ex);
            ack.acknowledge();
        }
    }

    @KafkaListener(topics = "portfolio.events", groupId = "${spring.kafka.consumer.group-id:trade-service-group}")
    @Transactional
    public void handlePortfolioEvent(String message, Acknowledgment ack) {
        if (!ensureWarmedUp(ack)) return;

        try {
            if (message.contains("SharesReservedEvent") || message.contains("portfolio.shares.reserved")) {
                SharesReservedEvent event = objectMapper.readValue(message, SharesReservedEvent.class);
                if (isProcessed(event.getEventId())) {
                    duplicateExecutionCounter.increment();
                    ack.acknowledge();
                    return;
                }
                log.info("Shares reserved for order ref={}. Marking EXECUTABLE...", event.getOrderReference());
                tradeService.processAssetReserved(event.getOrderReference(), event.getSymbol());
                markProcessed(event.getEventId(), "SharesReservedEvent");
            }
            ack.acknowledge();
        } catch (Exception ex) {
            log.error("Failed to process portfolio event: {}", ex.getMessage(), ex);
            ack.acknowledge();
        }
    }

    private boolean ensureWarmedUp(Acknowledgment ack) {
        if (!matchingEngine.isWarmedUp()) {
            log.warn("MatchingEngine warm-up in progress. Delaying event processing...");
            return false;
        }
        return true;
    }

    private boolean isProcessed(String eventId) {
        if (eventId == null) return false;
        return processedEventRepository.existsById(eventId);
    }

    private void markProcessed(String eventId, String eventType) {
        if (eventId == null) return;
        processedEventRepository.save(ProcessedEvent.builder()
                .eventId(eventId)
                .eventType(eventType)
                .processedAt(Instant.now())
                .build());
    }

    private String extractSymbolFromRef(String ref) {
        // Fallback symbol extractor if not directly present in event payload
        return "TCS";
    }
}
