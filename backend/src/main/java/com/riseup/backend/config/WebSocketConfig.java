package com.riseup.backend.config;

import com.riseup.backend.handler.IndicesWebSocketHandler;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;

@Configuration
@EnableWebSocket
public class WebSocketConfig implements WebSocketConfigurer {

    private final IndicesWebSocketHandler indicesWebSocketHandler;

    public WebSocketConfig(IndicesWebSocketHandler indicesWebSocketHandler) {
        this.indicesWebSocketHandler = indicesWebSocketHandler;
    }

    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
        // Expose endpoint on "/ws/indices" and allow all origins
        registry.addHandler(indicesWebSocketHandler, "/ws/indices")
                .setAllowedOrigins("*");
    }
}
