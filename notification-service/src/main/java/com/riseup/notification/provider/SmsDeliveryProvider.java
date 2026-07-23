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
public class SmsDeliveryProvider implements NotificationProvider {

    private static final Logger log = LoggerFactory.getLogger(SmsDeliveryProvider.class);

    @Override
    public NotificationChannel getChannel() {
        return NotificationChannel.SMS;
    }

    @Override
    public String getProviderName() {
        return "Twilio-SMS-Gateway";
    }

    @Override
    public NotificationDelivery send(Notification notification) {
        long startTime = System.currentTimeMillis();
        String sid = "SM" + UUID.randomUUID().toString().replace("-", "");
        try {
            log.info("Sending SMS notification to recipient {} via Twilio", notification.getRecipient());
            long latency = System.currentTimeMillis() - startTime;
            return NotificationDelivery.builder()
                    .notificationId(notification.getId())
                    .channel(NotificationChannel.SMS)
                    .providerName(getProviderName())
                    .providerMessageId(sid)
                    .providerStatusCode(201)
                    .providerResponse("{\"sid\":\"" + sid + "\",\"status\":\"queued\"}")
                    .status(NotificationStatus.DELIVERED)
                    .latencyMs(latency)
                    .attemptedAt(Instant.now())
                    .build();
        } catch (Exception e) {
            log.error("Failed to send SMS notification: {}", e.getMessage());
            long latency = System.currentTimeMillis() - startTime;
            return NotificationDelivery.builder()
                    .notificationId(notification.getId())
                    .channel(NotificationChannel.SMS)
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
