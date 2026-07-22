package com.riseup.backend.kafka.consumer;

import com.riseup.backend.core.constants.enums.MarketStatus;
import com.riseup.backend.kafka.event.MarketOverviewUpdatedEvent;
import com.riseup.backend.kafka.event.StockPriceUpdatedEvent;
import com.riseup.backend.kafka.service.IdempotentConsumerService;
import com.riseup.backend.marketdata.domain.Stock;
import com.riseup.backend.marketdata.dto.response.MarketOverviewMessage;
import com.riseup.backend.marketdata.repository.StockRepository;
import com.riseup.backend.marketdata.websocket.MarketWebSocketPublisher;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
@RequiredArgsConstructor
@Slf4j
public class MarketReplicaKafkaConsumer {

    private final StockRepository stockRepository;
    private final MarketWebSocketPublisher webSocketPublisher;
    private final IdempotentConsumerService idempotentConsumerService;

    @KafkaListener(
            topics = "${kafka.topic.market.price.updated:market.stock.price.updated}",
            groupId = "backend-replica-group"
    )
    @Transactional
    public void consumePriceUpdate(ConsumerRecord<String, Object> record, Acknowledgment ack) {
        Object value = record.value();
        if (!(value instanceof StockPriceUpdatedEvent event)) {
            log.warn("Received unknown event type on price update topic: {}", value);
            ack.acknowledge();
            return;
        }

        idempotentConsumerService.setupMdcContext(record, event);
        log.info("Processing replica stock price update for symbol={}", event.getSymbol());

        try {
            if (idempotentConsumerService.checkAndMarkProcessed(event.getEventId())) {
                log.info("Duplicate event detected, skipping: {}", event.getEventId());
                ack.acknowledge();
                return;
            }

            Stock stock = stockRepository.findBySymbol(event.getSymbol().toUpperCase())
                    .orElse(null);

            if (stock != null) {
                // Last-write-wins: check version
                Long localVersion = stock.getVersion();
                if (event.getEntityVersion() != null && localVersion != null && event.getEntityVersion() < localVersion) {
                    log.warn("LWW Protection: Dropping price update event for {} because event version ({}) is older than local version ({})",
                            stock.getSymbol(), event.getEntityVersion(), localVersion);
                } else {
                    stock.setCurrentPrice(event.getCurrentPrice());
                    stock.setDayHigh(event.getDayHigh());
                    stock.setDayLow(event.getDayLow());
                    stock.setVolume(event.getVolume());
                    if (event.getPreviousClose() != null) {
                        stock.setPreviousClose(event.getPreviousClose());
                    }
                    if (event.getMarketStatus() != null) {
                        stock.setMarketStatus(MarketStatus.valueOf(event.getMarketStatus()));
                    }
                    stockRepository.save(stock);
                    
                    // Broadcast WebSocket updates instantly to web clients
                    webSocketPublisher.broadcastStockUpdate(stock);
                }
            } else {
                log.warn("Stock symbol {} not found locally in backend database replica", event.getSymbol());
            }

        } catch (Exception e) {
            log.error("Failed to sync replica price for: {}", event.getSymbol(), e);
            throw e;
        } finally {
            idempotentConsumerService.clearMdcContext();
        }

        ack.acknowledge();
    }

    @KafkaListener(
            topics = "${kafka.topic.market.overview.updated:market.overview.updated}",
            groupId = "backend-replica-group"
    )
    @Transactional
    public void consumeOverviewUpdate(ConsumerRecord<String, Object> record, Acknowledgment ack) {
        Object value = record.value();
        if (!(value instanceof MarketOverviewUpdatedEvent event)) {
            log.warn("Received unknown event type on overview update topic: {}", value);
            ack.acknowledge();
            return;
        }

        idempotentConsumerService.setupMdcContext(record, event);
        log.info("Processing replica market overview update");

        try {
            if (idempotentConsumerService.checkAndMarkProcessed(event.getEventId())) {
                log.info("Duplicate event detected, skipping: {}", event.getEventId());
                ack.acknowledge();
                return;
            }

            // Broadcast overview updates to WebSocket clients
            webSocketPublisher.broadcastMarketOverview(new MarketOverviewMessage(
                    event.getMarketStatus(),
                    event.getGainers(),
                    event.getLosers(),
                    event.getUnchanged(),
                    event.getTotalMarketCap(),
                    Instant.now()
            ));

        } catch (Exception e) {
            log.error("Failed to sync replica overview", e);
            throw e;
        } finally {
            idempotentConsumerService.clearMdcContext();
        }

        ack.acknowledge();
    }
}
