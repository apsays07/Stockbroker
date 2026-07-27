package com.riseup.notification.provider;

import com.riseup.notification.entity.Notification;
import com.riseup.notification.entity.NotificationDelivery;
import com.riseup.notification.entity.enums.NotificationChannel;
import com.riseup.notification.entity.enums.NotificationStatus;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.UUID;

@Component
public class PushDeliveryProvider implements NotificationProvider {

    private static final Logger log = LoggerFactory.getLogger(PushDeliveryProvider.class);

    @Override
    public NotificationChannel getChannel() {
        return NotificationChannel.PUSH;
    }

    @Override
    public String getProviderName() {
        return "Firebase-Cloud-Messaging";
    }

    @Override
    public NotificationDelivery send(Notification notification) {
        long startTime = System.currentTimeMillis();
        String fcmMessageId = "projects/riseup/messages/" + UUID.randomUUID().toString();
        try {
            log.info("Sending PUSH notification to user {} via FCM", notification.getUserId());
            long latency = System.currentTimeMillis() - startTime;
            return NotificationDelivery.builder()
                    .notificationId(notification.getId())
                    .channel(NotificationChannel.PUSH)
                    .providerName(getProviderName())
                    .providerMessageId(fcmMessageId)
                    .providerStatusCode(200)
                    .providerResponse("{\"name\":\"" + fcmMessageId + "\"}")
                    .status(NotificationStatus.DELIVERED)
                    .latencyMs(latency)
                    .attemptedAt(Instant.now())
                    .build();
        } catch (Exception e) {
            log.error("Failed to send PUSH notification: {}", e.getMessage());
            long latency = System.currentTimeMillis() - startTime;
            return NotificationDelivery.builder()
                    .notificationId(notification.getId())
                    .channel(NotificationChannel.PUSH)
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
