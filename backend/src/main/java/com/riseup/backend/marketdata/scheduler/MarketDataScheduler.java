package com.riseup.backend.marketdata.scheduler;

import com.riseup.backend.marketdata.cache.CacheService;
import com.riseup.backend.marketdata.domain.Stock;
import com.riseup.backend.marketdata.domain.StockPriceHistory;
import com.riseup.backend.marketdata.dto.response.MarketOverviewMessage;
import com.riseup.backend.marketdata.dto.response.MarketOverviewResponse;
import com.riseup.backend.marketdata.dto.response.TopGainerResponse;
import com.riseup.backend.marketdata.dto.response.TopLoserResponse;
import com.riseup.backend.marketdata.repository.StockPriceHistoryRepository;
import com.riseup.backend.marketdata.repository.StockRepository;
import com.riseup.backend.marketdata.service.MarketDataService;
import com.riseup.backend.marketdata.websocket.MarketWebSocketPublisher;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.List;
import java.util.Random;

@Component
public class MarketDataScheduler {

    private static final Logger log = LoggerFactory.getLogger(MarketDataScheduler.class);
    private final Random random = new Random();

    private final StockRepository stockRepository;
    private final StockPriceHistoryRepository stockPriceHistoryRepository;
    private final CacheService cacheService;
    private final MarketWebSocketPublisher webSocketPublisher;
    private final MarketDataService marketDataService;

    public MarketDataScheduler(
            StockRepository stockRepository,
            StockPriceHistoryRepository stockPriceHistoryRepository,
            CacheService cacheService,
            MarketWebSocketPublisher webSocketPublisher,
            MarketDataService marketDataService) {
        this.stockRepository = stockRepository;
        this.stockPriceHistoryRepository = stockPriceHistoryRepository;
        this.cacheService = cacheService;
        this.webSocketPublisher = webSocketPublisher;
        this.marketDataService = marketDataService;
    }

    @Scheduled(fixedRate = 5000)
    @Transactional
    @org.springframework.cache.annotation.CacheEvict(value = "dashboard-summary", allEntries = true)
    public void simulateMarketMovement() {
        log.debug("Starting stock price simulation cycle...");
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

            // 1. Update Stock Table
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

            // 4a. Publish individual stock update WebSocket event
            webSocketPublisher.broadcastStockUpdate(stock);
        }

        // 3. Evict Caches
        cacheService.clear();

        // 4b. Publish WebSocket events for movers and overview
        try {
            List<TopGainerResponse> gainers = marketDataService.getTopGainers();
            List<TopLoserResponse> losers = marketDataService.getTopLosers();
            webSocketPublisher.broadcastTopMovers(gainers, losers);

            MarketOverviewResponse overview = marketDataService.getMarketOverview();
            MarketOverviewMessage overviewMsg = new MarketOverviewMessage(
                    overview.marketStatus(),
                    overview.gainers(),
                    overview.losers(),
                    overview.unchanged(),
                    overview.totalMarketCap(),
                    Instant.now()
            );
            webSocketPublisher.broadcastMarketOverview(overviewMsg);
        } catch (Exception e) {
            log.error("Failed to broadcast periodic websocket movers and overview details", e);
        }
    }
}
