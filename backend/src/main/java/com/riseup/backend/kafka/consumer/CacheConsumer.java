package com.riseup.backend.kafka.consumer;

import com.riseup.backend.kafka.event.BaseEvent;
import com.riseup.backend.kafka.event.PortfolioUpdatedEvent;
import com.riseup.backend.kafka.event.WatchlistUpdatedEvent;
import com.riseup.backend.kafka.service.IdempotentConsumerService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.slf4j.Marker;
import org.slf4j.MarkerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@ConditionalOnProperty(name = "app.kafka.enabled", havingValue = "true")
@RequiredArgsConstructor
@Slf4j
public class CacheConsumer {

    private final CacheManager cacheManager;
    private final IdempotentConsumerService idempotencyService;

    @KafkaListener(
            topics = {"portfolio.events", "market-events", "watchlist-events"},
            groupId = "riseup-cache-group",
            concurrency = "${spring.kafka.listener.concurrency:3}"
    )
    public void consume(ConsumerRecord<String, Object> record, Acknowledgment ack) {
        Object value = record.value();
        
        String eventId = (value instanceof BaseEvent) ? ((BaseEvent) value).getEventId() : "N/A";
        String traceId = org.slf4j.MDC.get("traceId");
        String correlationId = org.slf4j.MDC.get("correlationId");
        Marker performanceMarker = MarkerFactory.getMarker("PERFORMANCE");
        log.info(performanceMarker, "Kafka Consumer: Topic={}, Partition={}, Offset={}, Key={}, ConsumerGroup=\"riseup-cache-group\", EventId={}, CorrelationId={}, TraceId={}",
                record.topic(), record.partition(), record.offset(), record.key(), eventId, correlationId, traceId);


        if (value instanceof BaseEvent event) {
            idempotencyService.setupMdcContext(record, event);
            try {
                if (idempotencyService.checkAndMarkProcessed(event.getEventId())) {
                    ack.acknowledge();
                    return;
                }

                switch (event.getEventType()) {
                    case "portfolio.updated":
                        evictPortfolio(event.getUserId());
                        break;
                    case "watchlist.updated":
                        evictWatchlist(event.getUserId());
                        break;
                    case "market.updated":
                        evictMarket();
                        break;
                    default:
                        log.warn("Unknown cache eviction event type: {}", event.getEventType());
                }

                log.info("Successfully evicted cache regions for event: {}", event.getEventId());

            } catch (Exception e) {
                log.error("Failed to process event for cache eviction: {}", event.getEventId(), e);
                throw e;
            } finally {
                idempotencyService.clearMdcContext();
            }
        } else {
            log.warn("Unknown payload type in cache consumer: {}", value);
        }

        ack.acknowledge();
    }

    private void evictPortfolio(UUID userId) {
        if (userId == null) return;
        Cache summaryCache = cacheManager.getCache("portfolio-summary");
        if (summaryCache != null) {
            summaryCache.evict(userId);
            log.debug("Evicted portfolio-summary cache for user: {}", userId);
        }
        Cache holdingsCache = cacheManager.getCache("portfolio-holdings");
        if (holdingsCache != null) {
            holdingsCache.clear();
            log.debug("Cleared portfolio-holdings cache due to portfolio update for user: {}", userId);
        }
        Cache dashboardCache = cacheManager.getCache("dashboard");
        if (dashboardCache != null) {
            dashboardCache.evict(userId);
            log.debug("Evicted dashboard cache for user: {}", userId);
        }
    }

    private void evictWatchlist(UUID userId) {
        if (userId == null) return;
        Cache watchlistCache = cacheManager.getCache("watchlist");
        if (watchlistCache != null) {
            watchlistCache.evict(userId);
            log.debug("Evicted watchlist cache for user: {}", userId);
        }
        Cache watchlistSummaryCache = cacheManager.getCache("watchlist-summary");
        if (watchlistSummaryCache != null) {
            watchlistSummaryCache.evict(userId);
            log.debug("Evicted watchlist-summary cache for user: {}", userId);
        }
    }

    private void evictMarket() {
        Cache marketData = cacheManager.getCache("market-data");
        if (marketData != null) {
            marketData.clear();
            log.debug("Cleared market-data cache");
        }
        Cache overview = cacheManager.getCache("market-overview");
        if (overview != null) {
            overview.clear();
            log.debug("Cleared market-overview cache");
        }
    }
}
