package com.riseup.backend.marketdata.scheduler;

import com.riseup.backend.marketdata.dto.response.TopGainerResponse;
import com.riseup.backend.marketdata.dto.response.TopLoserResponse;
import com.riseup.backend.marketdata.service.MarketDataService;
import com.riseup.backend.marketdata.websocket.MarketWebSocketPublisher;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class WebSocketBroadcastScheduler {

    private final MarketWebSocketPublisher webSocketPublisher;
    private final MarketDataService marketDataService;

    @Scheduled(fixedRate = 5000)
    public void broadcastMovers() {
        log.debug("Broadcasting top movers from replica database to websocket clients...");
        try {
            List<TopGainerResponse> gainers = marketDataService.getTopGainers();
            List<TopLoserResponse> losers = marketDataService.getTopLosers();
            webSocketPublisher.broadcastTopMovers(gainers, losers);
        } catch (Exception e) {
            log.error("Failed to broadcast periodic websocket movers from replica", e);
        }
    }
}
