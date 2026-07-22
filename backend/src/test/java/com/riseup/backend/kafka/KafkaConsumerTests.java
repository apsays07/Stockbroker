package com.riseup.backend.kafka;

import com.riseup.backend.email.service.EmailService;
import com.riseup.backend.email.service.SmsPublisher;
import com.riseup.backend.kafka.consumer.NotificationConsumer;
import com.riseup.backend.kafka.event.EmailNotificationEvent;
import com.riseup.backend.kafka.event.SmsNotificationEvent;
import com.riseup.backend.kafka.service.IdempotentConsumerService;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.kafka.support.Acknowledgment;

import java.util.UUID;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class KafkaConsumerTests {

    @Mock
    private EmailService emailService;

    @Mock
    private SmsPublisher smsPublisher;

    @Mock
    private IdempotentConsumerService idempotencyService;

    @Mock
    private Acknowledgment acknowledgment;

    @InjectMocks
    private NotificationConsumer consumer;

    @Test
    public void testConsumeEmailNotificationEvent() throws Exception {
        EmailNotificationEvent event = EmailNotificationEvent.builder()
                .userId(UUID.randomUUID())
                .eventId("event-123")
                .eventType("notification.email")
                .recipient("test@test.com")
                .subject("Test Subject")
                .templateName("WELCOME")
                .build();

        ConsumerRecord<String, Object> record = new ConsumerRecord<>("notification-events", 0, 0L, "key", event);
        when(idempotencyService.checkAndMarkProcessed(anyString())).thenReturn(false);

        consumer.consume(record, acknowledgment);

        verify(emailService, times(1)).sendEmail();
        verify(acknowledgment, times(1)).acknowledge();
    }

    @Test
    public void testConsumeSmsNotificationEvent() {
        SmsNotificationEvent event = SmsNotificationEvent.builder()
                .userId(UUID.randomUUID())
                .eventId("event-456")
                .eventType("notification.sms")
                .phoneNumber("9876543210")
                .message("Hello OTP")
                .build();

        ConsumerRecord<String, Object> record = new ConsumerRecord<>("notification-events", 0, 0L, "key", event);
        when(idempotencyService.checkAndMarkProcessed(anyString())).thenReturn(false);

        consumer.consume(record, acknowledgment);

        verify(smsPublisher, times(1)).sendSms("9876543210", "Hello OTP");
        verify(acknowledgment, times(1)).acknowledge();
    }
}
