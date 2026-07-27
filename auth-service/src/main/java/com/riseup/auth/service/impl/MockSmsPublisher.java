package com.riseup.auth.service.impl;

import com.riseup.auth.service.SmsPublisher;
import com.riseup.auth.service.KafkaDirectPublisher;
import com.riseup.backend.kafka.event.SmsNotificationEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@Slf4j
public class MockSmsPublisher implements SmsPublisher {

    @Value("${app.kafka.enabled:false}")
    private boolean kafkaEnabled;

    @Autowired(required = false)
    private KafkaDirectPublisher kafkaDirectPublisher;

    @Override
    public void sendSms(String phoneNumber, String message) {
        log.info("Sending Mock SMS to {}: {}", phoneNumber, message);
        if (kafkaEnabled && kafkaDirectPublisher != null) {
            SmsNotificationEvent event = SmsNotificationEvent.builder()
                    .eventId(UUID.randomUUID().toString())
                    .eventType("notification.sms")
                    .timestamp(java.time.Instant.now())
                    .phoneNumber(phoneNumber)
                    .message(message)
                    .build();
            kafkaDirectPublisher.publish(event);
            log.info("Dispatched SmsNotificationEvent to Kafka for {}", phoneNumber);
        }
    }
}
