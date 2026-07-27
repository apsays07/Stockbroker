package com.riseup.trade.consumer;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.riseup.backend.kafka.event.StockPriceUpdatedEvent;
import com.riseup.trade.entity.Stock;
import com.riseup.trade.repository.StockRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@Slf4j
public class StockReplicaConsumer {

    private final StockRepository stockRepository;
    private final ObjectMapper objectMapper;

    public StockReplicaConsumer(StockRepository stockRepository, ObjectMapper objectMapper) {
        this.stockRepository = stockRepository;
        this.objectMapper = objectMapper;
    }

    @KafkaListener(topics = "market.events", groupId = "${spring.kafka.consumer.group-id:trade-service-group}")
    @Transactional
    public void handleStockEvent(String message, Acknowledgment ack) {
        try {
            if (message.contains("StockPriceUpdatedEvent") || message.contains("stock.price.updated")) {
                StockPriceUpdatedEvent event = objectMapper.readValue(message, StockPriceUpdatedEvent.class);

                Stock stock = stockRepository.findBySymbol(event.getSymbol())
                        .orElseGet(() -> Stock.builder()
                                .symbol(event.getSymbol())
                                .name(event.getSymbol())
                                .isActive(true)
                                .marketStatus("OPEN")
                                .build());

                stock.setCurrentPrice(event.getCurrentPrice());
                stockRepository.save(stock);
                log.debug("Replicated stock price in trade_db: symbol={}, price={}", event.getSymbol(), event.getCurrentPrice());
            }
            ack.acknowledge();
        } catch (Exception ex) {
            log.error("Failed to process stock replica event: {}", ex.getMessage(), ex);
            ack.acknowledge();
        }
    }
}
