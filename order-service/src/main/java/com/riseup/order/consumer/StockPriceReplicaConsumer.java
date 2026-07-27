package com.riseup.order.consumer;

import com.riseup.backend.kafka.event.StockPriceUpdatedEvent;
import com.riseup.order.entity.Stock;
import com.riseup.order.repository.StockRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@Slf4j
@RequiredArgsConstructor
public class StockPriceReplicaConsumer {

    private final StockRepository stockRepository;

    @KafkaListener(
            topics = "${kafka.topic.market.price.updated:market.stock.price.updated}",
            groupId = "order-service-price-replica-group",
            containerFactory = "kafkaListenerContainerFactory"
    )
    @Transactional
    public void consume(ConsumerRecord<String, Object> record, Acknowledgment ack) {
        Object value = record.value();
        if (!(value instanceof StockPriceUpdatedEvent event)) {
            ack.acknowledge();
            return;
        }

        log.debug("StockPriceReplicaConsumer: received price update for symbol={}", event.getSymbol());

        try {
            Stock stock = stockRepository.findBySymbol(event.getSymbol().toUpperCase())
                    .orElse(null);

            if (stock != null) {
                // Last-Write-Wins protection
                Long localVersion = stock.getVersion();
                if (event.getEntityVersion() != null && localVersion != null && event.getEntityVersion() < localVersion) {
                    log.warn("LWW Protection: Dropping price update event for {} because event version ({}) is older than local version ({})",
                            stock.getSymbol(), event.getEntityVersion(), localVersion);
                } else {
                    stock.setCurrentPrice(event.getCurrentPrice());
                    stock.setDayHigh(event.getDayHigh());
                    stock.setDayLow(event.getDayLow());
                    stock.setVolume(event.getVolume());
                    if (event.getMarketStatus() != null) {
                        stock.setMarketStatus(event.getMarketStatus());
                    }
                    stockRepository.save(stock);
                }
            } else {
                log.warn("Stock symbol {} not found locally in order database replica. Creating dynamic record.", event.getSymbol());
                Stock newStock = Stock.builder()
                        .id(Math.abs((long) event.getSymbol().hashCode()))
                        .symbol(event.getSymbol().toUpperCase())
                        .companyName(event.getSymbol() + " Ltd.")
                        .currentPrice(event.getCurrentPrice())
                        .dayHigh(event.getDayHigh())
                        .dayLow(event.getDayLow())
                        .volume(event.getVolume())
                        .marketStatus(event.getMarketStatus() != null ? event.getMarketStatus() : "OPEN")
                        .isActive(true)
                        .build();
                stockRepository.save(newStock);
            }
        } catch (Exception e) {
            log.error("Failed to sync stock replica price for symbol={}", event.getSymbol(), e);
        } finally {
            ack.acknowledge();
        }
    }
}
