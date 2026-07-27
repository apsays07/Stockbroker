package com.riseup.market.scheduler;

import com.riseup.market.entity.Stock;
import com.riseup.market.entity.StockPriceHistory;
import com.riseup.market.kafka.event.StockPriceUpdatedEvent;
import com.riseup.market.outbox.OutboxService;
import com.riseup.market.repository.StockPriceHistoryRepository;
import com.riseup.market.repository.StockRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.javacrumbs.shedlock.spring.annotation.SchedulerLock;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.List;
import java.util.Random;

@Component
@RequiredArgsConstructor
@Slf4j
public class PriceRefreshScheduler {

    private final StockRepository stockRepository;
    private final StockPriceHistoryRepository stockPriceHistoryRepository;
    private final OutboxService outboxService;
    private final Random random = new Random();

    @Scheduled(fixedRate = 5000)
    @SchedulerLock(name = "PriceRefreshScheduler_simulate", lockAtMostFor = "4s", lockAtLeastFor = "1s")
    @Transactional
    @CacheEvict(value = "stocks", allEntries = true)
    public void simulatePriceUpdates() {
        log.debug("Starting distributed stock price fluctuation simulation cycle...");
        List<Stock> stocks = stockRepository.findByIsActiveTrue();

        for (Stock stock : stocks) {
            BigDecimal openPrice = stock.getCurrentPrice();

            // Random price change between -0.50% and +0.50%
            double changePercent = (random.nextDouble() * 1.0 - 0.5) / 100.0;
            BigDecimal priceChange = openPrice.multiply(BigDecimal.valueOf(changePercent));
            BigDecimal closePrice = openPrice.add(priceChange);

            if (closePrice.compareTo(BigDecimal.ZERO) <= 0) {
                closePrice = BigDecimal.valueOf(0.01);
            }
            closePrice = closePrice.setScale(4, RoundingMode.HALF_UP);

            BigDecimal lowPrice = openPrice.min(closePrice);
            BigDecimal highPrice = openPrice.max(closePrice);

            // Random volume between 100 and 5000
            long addedVolume = 100 + random.nextInt(4901);
            long newVolume = stock.getVolume() + addedVolume;

            // 1. Update Stock Table (Optimistic locking version increments automatically)
            stock.setCurrentPrice(closePrice);
            stock.setVolume(newVolume);

            if (stock.getDayHigh() == null || closePrice.compareTo(stock.getDayHigh()) > 0) {
                stock.setDayHigh(closePrice);
            }
            if (stock.getDayLow() == null || closePrice.compareTo(stock.getDayLow()) < 0) {
                stock.setDayLow(closePrice);
            }
            stockRepository.save(stock);

            // 2. Insert StockPriceHistory
            StockPriceHistory history = StockPriceHistory.builder()
                    .stock(stock)
                    .openPrice(openPrice)
                    .highPrice(highPrice)
                    .lowPrice(lowPrice)
                    .closePrice(closePrice)
                    .volume(addedVolume)
                    .recordedAt(Instant.now())
                    .build();
            stockPriceHistoryRepository.save(history);

            // 3. Save transactional outbox event
            StockPriceUpdatedEvent event = StockPriceUpdatedEvent.builder()
                    .eventId(UUID().toString()) // wait, we can construct or use UUID
                    .symbol(stock.getSymbol())
                    .currentPrice(closePrice)
                    .previousClose(stock.getPreviousClose())
                    .dayHigh(stock.getDayHigh())
                    .dayLow(stock.getDayLow())
                    .volume(newVolume)
                    .marketStatus(stock.getMarketStatus().name())
                    .entityVersion(stock.getVersion())
                    .eventType("market.stock.price.updated")
                    .build();
            outboxService.createOutboxEvent(event);
        }
        log.info("Simulated price movements for {} stocks successfully", stocks.size());
    }

    private java.util.UUID UUID() {
        return java.util.UUID.randomUUID();
    }
}
