package com.riseup.market.scheduler;

import com.riseup.market.dto.MarketOverviewResponse;
import com.riseup.market.kafka.event.MarketOverviewUpdatedEvent;
import com.riseup.market.outbox.OutboxService;
import com.riseup.market.service.IndexService;
import com.riseup.market.service.StockService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.javacrumbs.shedlock.spring.annotation.SchedulerLock;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Component
@RequiredArgsConstructor
@Slf4j
public class MarketOverviewScheduler {

    private final IndexService indexService;
    private final StockService stockService;
    private final OutboxService outboxService;

    @Scheduled(fixedRate = 15000)
    @SchedulerLock(name = "MarketOverviewScheduler_update", lockAtMostFor = "12s", lockAtLeastFor = "3s")
    @Transactional
    public void updateOverviewAndIndices() {
        log.debug("Refreshing indices and overview statistics...");
        
        // 1. Update index quotes (Yahoo / Mock fallbacks)
        indexService.updateIndices();

        try {
            // 2. Fetch current overview numbers
            MarketOverviewResponse overview = stockService.getMarketOverview();

            // 3. Save overview event to outbox
            MarketOverviewUpdatedEvent event = MarketOverviewUpdatedEvent.builder()
                    .eventId(UUID.randomUUID().toString())
                    .marketStatus(overview.marketStatus())
                    .totalStocks(overview.totalStocks())
                    .gainers(overview.gainers())
                    .losers(overview.losers())
                    .unchanged(overview.unchanged())
                    .totalMarketCap(overview.totalMarketCap())
                    .eventType("market.overview.updated")
                    .build();

            outboxService.createOutboxEvent(event);
            log.info("Updated market overview stored to outbox");
        } catch (Exception e) {
            log.error("Failed to construct or store market overview event", e);
        }
    }
}
