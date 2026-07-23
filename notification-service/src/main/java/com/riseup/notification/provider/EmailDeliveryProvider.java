package com.riseup.notification.provider;

import com.riseup.notification.entity.Notification;
import com.riseup.notification.entity.NotificationDelivery;
import com.riseup.notification.entity.enums.NotificationChannel;
import com.riseup.notification.entity.enums.NotificationStatus;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Component;

import jakarta.mail.internet.MimeMessage;
import java.time.Instant;
import java.util.UUID;

@Component
public class EmailDeliveryProvider implements NotificationProvider {

    private static final Logger log = LoggerFactory.getLogger(EmailDeliveryProvider.class);

    private final JavaMailSender mailSender;

    public EmailDeliveryProvider(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    @Override
    public NotificationChannel getChannel() {
        return NotificationChannel.EMAIL;
    }

    @Override
    public String getProviderName() {
        return "SMTP-JavaMailSender";
    }

    @Override
    public NotificationDelivery send(Notification notification) {
        long startTime = System.currentTimeMillis();
        String messageId = "msg-" + UUID.randomUUID().toString();
        try {
            log.info("Sending EMAIL notification to {} via SMTP", notification.getRecipient());
            MimeMessage mimeMessage = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, true, "UTF-8");
            helper.setTo(notification.getRecipient());
            helper.setSubject(notification.getSubject() != null ? notification.getSubject() : "RiseUp Platform Notification");
            helper.setText(notification.getContent(), true);

            mailSender.send(mimeMessage);

            long latency = System.currentTimeMillis() - startTime;
            return NotificationDelivery.builder()
                    .notificationId(notification.getId())
                    .channel(NotificationChannel.EMAIL)
                    .providerName(getProviderName())
                    .providerMessageId(messageId)
                    .providerStatusCode(200)
                    .providerResponse("250 OK - Message accepted for delivery")
                    .status(NotificationStatus.DELIVERED)
                    .latencyMs(latency)
                    .attemptedAt(Instant.now())
                    .build();
        } catch (Exception e) {
            log.error("Failed to send EMAIL notification to {}: {}", notification.getRecipient(), e.getMessage());
            long latency = System.currentTimeMillis() - startTime;
            return NotificationDelivery.builder()
                    .notificationId(notification.getId())
                    .channel(NotificationChannel.EMAIL)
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
