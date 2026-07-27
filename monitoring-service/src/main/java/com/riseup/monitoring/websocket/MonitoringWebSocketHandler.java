package com.riseup.monitoring.websocket;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;

@Component
public class MonitoringWebSocketHandler {

    private static final Logger log = LoggerFactory.getLogger(MonitoringWebSocketHandler.class);

    private final SimpMessagingTemplate messagingTemplate;

    public MonitoringWebSocketHandler(SimpMessagingTemplate messagingTemplate) {
        this.messagingTemplate = messagingTemplate;
    }

    public void broadcastHealthUpdate(String destination, Object payload) {
        try {
            log.info("Broadcasting monitoring update to STOMP destination {}", destination);
            messagingTemplate.convertAndSend(destination, payload);
        } catch (Exception e) {
            log.error("Failed to broadcast WebSocket monitoring message: {}", e.getMessage());
        }
    }
}
