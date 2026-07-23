package com.riseup.notification.provider;

import com.riseup.notification.dto.NotificationDTO;
import com.riseup.notification.entity.Notification;
import com.riseup.notification.entity.NotificationDelivery;
import com.riseup.notification.entity.enums.NotificationChannel;
import com.riseup.notification.entity.enums.NotificationStatus;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.UUID;

@Component
public class WebSocketDeliveryProvider implements NotificationProvider {

    private static final Logger log = LoggerFactory.getLogger(WebSocketDeliveryProvider.class);

    private final SimpMessagingTemplate messagingTemplate;

    public WebSocketDeliveryProvider(SimpMessagingTemplate messagingTemplate) {
        this.messagingTemplate = messagingTemplate;
    }

    @Override
    public NotificationChannel getChannel() {
        return NotificationChannel.IN_APP;
    }

    @Override
    public String getProviderName() {
        return "STOMP-WebSocket-Broker";
    }

    @Override
    public NotificationDelivery send(Notification notification) {
        long startTime = System.currentTimeMillis();
        String wsMessageId = "ws-" + UUID.randomUUID().toString();
        try {
            String destination = "/topic/notifications/" + notification.getUserId();
            log.info("Broadcasting IN_APP notification to STOMP destination {}", destination);

            NotificationDTO dto = NotificationDTO.builder()
                    .id(notification.getId())
                    .tenantId(notification.getTenantId())
                    .eventId(notification.getEventId())
                    .userId(notification.getUserId())
                    .channel(notification.getChannel().name())
                    .category(notification.getCategory().name())
                    .priority(notification.getPriority().name())
                    .recipient(notification.getRecipient())
                    .subject(notification.getSubject())
                    .content(notification.getContent())
                    .notificationSequence(notification.getNotificationSequence())
                    .status(NotificationStatus.DELIVERED.name())
                    .readStatus(notification.getReadStatus())
                    .createdAt(notification.getCreatedAt())
                    .build();

            messagingTemplate.convertAndSend(destination, dto);

            long latency = System.currentTimeMillis() - startTime;
            return NotificationDelivery.builder()
                    .notificationId(notification.getId())
                    .channel(NotificationChannel.IN_APP)
                    .providerName(getProviderName())
                    .providerMessageId(wsMessageId)
                    .providerStatusCode(200)
                    .providerResponse("STOMP convertAndSend broadcast ok")
                    .status(NotificationStatus.DELIVERED)
                    .latencyMs(latency)
                    .attemptedAt(Instant.now())
                    .build();
        } catch (Exception e) {
            log.error("Failed to broadcast WebSocket notification to user {}: {}", notification.getUserId(), e.getMessage());
            long latency = System.currentTimeMillis() - startTime;
            return NotificationDelivery.builder()
                    .notificationId(notification.getId())
                    .channel(NotificationChannel.IN_APP)
                    .providerName(getProviderName())
                    .providerStatusCode(500)
                    .errorMessage(e.getMessage())
                    .status(NotificationStatus.RETRYING)
                    .latencyMs(latency)
                    .attemptedAt(Instant.now())
                    .build();
        }
    }
}
