package com.riseup.notification.health;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class WebSocketHealthIndicator implements HealthIndicator {

    private final SimpMessagingTemplate messagingTemplate;

    @Override
    public Health health() {
        if (messagingTemplate != null) {
            return Health.up()
                    .withDetail("stompBroker", "SimpleBroker UP")
                    .withDetail("destinationPrefix", "/topic")
                    .build();
        }
        return Health.down().withDetail("websocket", "SimpMessagingTemplate null").build();
    }
}
