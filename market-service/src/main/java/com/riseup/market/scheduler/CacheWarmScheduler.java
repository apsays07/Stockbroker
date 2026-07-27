package com.riseup.market.scheduler;

import com.riseup.market.service.IndexService;
import com.riseup.market.service.StockService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class CacheWarmScheduler {

    private final IndexService indexService;
    private final StockService stockService;

    @EventListener(ApplicationReadyEvent.class)
    public void warmCache() {
        log.info("Starting startup cache warming sequence...");
        try {
            // Warm indices cache
            indexService.getIndicesData();
            // Warm market overview cache
            stockService.getMarketOverview();
            // Warm top movers cache
            stockService.getTopGainers();
            stockService.getTopLosers();
            
            log.info("Startup cache warming completed successfully");
        } catch (Exception e) {
            log.error("Startup cache warming failed: {}", e.getMessage());
        }
    }
}
