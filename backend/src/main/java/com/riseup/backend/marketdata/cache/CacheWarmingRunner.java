package com.riseup.backend.marketdata.cache;

import com.riseup.backend.marketdata.service.MarketDataService;
import com.riseup.backend.service.IndexService;
import io.github.resilience4j.bulkhead.Bulkhead;
import io.github.resilience4j.bulkhead.BulkheadRegistry;
import io.micrometer.observation.Observation;
import io.micrometer.observation.ObservationRegistry;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "app.cache.enabled", havingValue = "true", matchIfMissing = true)
@Slf4j
public class CacheWarmingRunner implements CommandLineRunner {

    private final MarketDataService marketDataService;
    private final IndexService indexService;
    private final ObservationRegistry observationRegistry;
    private final BulkheadRegistry bulkheadRegistry;

    public CacheWarmingRunner(
            MarketDataService marketDataService, 
            IndexService indexService, 
            ObservationRegistry observationRegistry,
            BulkheadRegistry bulkheadRegistry) {
        this.marketDataService = marketDataService;
        this.indexService = indexService;
        this.observationRegistry = observationRegistry;
        this.bulkheadRegistry = bulkheadRegistry;
    }

    @Override
    public void run(String... args) {
        Bulkhead bulkhead = bulkheadRegistry.bulkhead("cacheWarming");
        bulkhead.executeRunnable(() -> 
            Observation.createNotStarted("job.cache-warming", observationRegistry)
                .observe(() -> {
                    log.info("Starting Cache Warming for major market resources...");
                    try {
                        marketDataService.getMarketOverview();
                        marketDataService.getTopGainers();
                        marketDataService.getTopLosers();
                        indexService.getIndicesData();
                        log.info("Cache Warming completed successfully.");
                    } catch (Exception e) {
                        log.warn("Cache warming failed: {}. This is safe if database or Redis is not fully ready.", e.getMessage());
                    }
                })
        );
    }
}
