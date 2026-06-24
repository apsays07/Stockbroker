package com.riseup.backend.marketdata.websocket;

import com.riseup.backend.marketdata.domain.Stock;
import com.riseup.backend.marketdata.dto.response.MarketOverviewMessage;
import com.riseup.backend.marketdata.dto.response.TopGainerResponse;
import com.riseup.backend.marketdata.dto.response.TopLoserResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

@Component
public class MarketWebSocketPublisher {

    private static final Logger log = LoggerFactory.getLogger(MarketWebSocketPublisher.class);
    private final SimpMessagingTemplate messagingTemplate;

    public MarketWebSocketPublisher(SimpMessagingTemplate messagingTemplate) {
        this.messagingTemplate = messagingTemplate;
    }

    public void broadcastStockUpdate(Stock stock) {
        log.debug("Broadcasting stock update to /ws/stocks for symbol={}", stock.getSymbol());
        try {
            messagingTemplate.convertAndSend("/ws/stocks", com.riseup.backend.marketdata.mapper.StockMapper.toStockResponse(stock));
        } catch (Exception e) {
            log.error("Failed to broadcast stock update", e);
        }
    }

    public void broadcastTopMovers(List<TopGainerResponse> gainers, List<TopLoserResponse> losers) {
        log.debug("Broadcasting top movers to /ws/top-movers");
        try {
            messagingTemplate.convertAndSend("/ws/top-movers", Map.of(
                "gainers", gainers,
                "losers", losers
            ));
        } catch (Exception e) {
            log.error("Failed to broadcast top movers", e);
        }
    }

    public void broadcastMarketOverview(MarketOverviewMessage overview) {
        log.debug("Broadcasting market overview to /ws/market-overview");
        try {
            messagingTemplate.convertAndSend("/ws/market-overview", overview);
        } catch (Exception e) {
            log.error("Failed to broadcast market overview", e);
        }
    }

    public void sendNotification(String email, com.riseup.backend.notifications.dto.response.NotificationResponse notification) {
        log.debug("Sending user-specific notification to user={} destination=/notifications", email);
        try {
            messagingTemplate.convertAndSendToUser(email, "/notifications", notification);
        } catch (Exception e) {
            log.error("Failed to send notification to user {}", email, e);
        }
    }
}
