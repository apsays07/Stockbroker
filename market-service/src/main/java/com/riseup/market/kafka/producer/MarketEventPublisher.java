package com.riseup.market.kafka.producer;

import com.riseup.backend.kafka.event.BaseEvent;
import com.riseup.market.kafka.event.MarketOverviewUpdatedEvent;
import com.riseup.market.kafka.event.MarketStatusChangedEvent;
import com.riseup.market.kafka.event.StockPriceUpdatedEvent;
import com.riseup.market.kafka.event.WatchlistUpdatedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class MarketEventPublisher {

    private final KafkaTemplate<String, Object> kafkaTemplate;

    @Value("${kafka.topic.market.price.updated}")
    private String priceUpdatedTopic;

    @Value("${kafka.topic.market.overview.updated}")
    private String overviewUpdatedTopic;

    @Value("${kafka.topic.market.status.changed}")
    private String statusChangedTopic;

    @Value("${kafka.topic.watchlist.updated}")
    private String watchlistUpdatedTopic;

    public void publish(BaseEvent event) {
        String topic = determineTopic(event);
        if (topic == null) {
            log.error("Unable to determine Kafka topic for event type: {}", event.getEventType());
            return;
        }

        String key = determinePartitionKey(event);
        
        log.debug("Publishing event to Kafka: topic={}, key={}, eventId={}", topic, key, event.getEventId());
        
        kafkaTemplate.send(topic, key, event).whenComplete((result, ex) -> {
            if (ex != null) {
                log.error("Failed to publish event to topic={}: eventId={}", topic, event.getEventId(), ex);
                throw new RuntimeException("Kafka publish failed", ex);
            } else {
                log.debug("Successfully published event to topic={}: eventId={}, offset={}", 
                        topic, event.getEventId(), result.getRecordMetadata().offset());
            }
        });
    }

    private String determineTopic(BaseEvent event) {
        if (event instanceof StockPriceUpdatedEvent) {
            return priceUpdatedTopic;
        } else if (event instanceof MarketOverviewUpdatedEvent) {
            return overviewUpdatedTopic;
        } else if (event instanceof MarketStatusChangedEvent) {
            return statusChangedTopic;
        } else if (event instanceof WatchlistUpdatedEvent) {
            return watchlistUpdatedTopic;
        }
        
        // Fallback checks by eventType name
        String type = event.getEventType();
        if ("market.stock.price.updated".equals(type)) {
            return priceUpdatedTopic;
        } else if ("market.overview.updated".equals(type)) {
            return overviewUpdatedTopic;
        } else if ("market.status.changed".equals(type)) {
            return statusChangedTopic;
        } else if ("watchlist.updated".equals(type)) {
            return watchlistUpdatedTopic;
        }
        
        return null;
    }

    private String determinePartitionKey(BaseEvent event) {
        if (event instanceof StockPriceUpdatedEvent priceEvent) {
            return priceEvent.getSymbol();
        } else if (event instanceof WatchlistUpdatedEvent watchlistEvent) {
            return watchlistEvent.getUserId().toString();
        }
        return event.getUserId() != null ? event.getUserId().toString() : event.getEventId();
    }
}
