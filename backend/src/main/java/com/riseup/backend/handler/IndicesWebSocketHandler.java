package com.riseup.backend.handler;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.riseup.backend.service.IndexService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.io.IOException;
import java.time.Instant;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArraySet;

@Component
public class IndicesWebSocketHandler extends TextWebSocketHandler {

    private static final Logger log = LoggerFactory.getLogger(IndicesWebSocketHandler.class);
    private final Set<WebSocketSession> sessions = new CopyOnWriteArraySet<>();
    private final IndexService indexService;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public IndicesWebSocketHandler(IndexService indexService) {
        this.indexService = indexService;
    }

    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        sessions.add(session);
        log.info("🟢 Client connected: {}", session.getId());
        
        // Send initial data immediately upon connection
        sendDataToSession(session);
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) throws Exception {
        sessions.remove(session);
        log.info("🔴 Client disconnected: {}", session.getId());
    }

    @Override
    public void handleTransportError(WebSocketSession session, Throwable exception) throws Exception {
        log.error("Transport error for session {}: {}", session.getId(), exception.getMessage());
        sessions.remove(session);
        try {
            session.close();
        } catch (IOException e) {
            log.error("Error closing session: {}", e.getMessage());
        }
    }

    @Scheduled(fixedRate = 5000)
    public void broadcastIndices() {
        if (sessions.isEmpty()) {
            return;
        }
        
        log.debug("Broadcasting indices to {} clients", sessions.size());
        String payload = createPayload();
        if (payload == null) {
            return;
        }

        TextMessage message = new TextMessage(payload);
        for (WebSocketSession session : sessions) {
            if (session.isOpen()) {
                try {
                    session.sendMessage(message);
                } catch (IOException e) {
                    log.error("Error sending message to session {}: {}", session.getId(), e.getMessage());
                }
            }
        }
    }

    private void sendDataToSession(WebSocketSession session) {
        if (session.isOpen()) {
            try {
                String payload = createPayload();
                if (payload != null) {
                    session.sendMessage(new TextMessage(payload));
                }
            } catch (IOException e) {
                log.error("Error sending initial data to session {}: {}", session.getId(), e.getMessage());
            }
        }
    }

    private String createPayload() {
        try {
            var data = indexService.getIndicesData();
            Map<String, Object> response = Map.of(
                    "type", "INDICES_UPDATE",
                    "data", data,
                    "time", Instant.now().toString()
            );
            return objectMapper.writeValueAsString(response);
        } catch (Exception e) {
            log.error("Error creating WebSocket payload: {}", e.getMessage());
            return null;
        }
    }
}
