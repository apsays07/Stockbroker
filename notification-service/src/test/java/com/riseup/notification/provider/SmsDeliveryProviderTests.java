package com.riseup.notification.provider;

import com.riseup.notification.entity.Notification;
import com.riseup.notification.entity.NotificationDelivery;
import com.riseup.notification.entity.enums.NotificationChannel;
import com.riseup.notification.entity.enums.NotificationStatus;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class SmsDeliveryProviderTests {

    private final SmsDeliveryProvider smsDeliveryProvider = new SmsDeliveryProvider();

    @Test
    void testSendSmsSuccess() {
        Notification notification = Notification.builder()
                .id(2L)
                .userId(UUID.randomUUID())
                .recipient("+1234567890")
                .content("Your OTP code is 123456")
                .channel(NotificationChannel.SMS)
                .build();

        NotificationDelivery delivery = smsDeliveryProvider.send(notification);

        assertNotNull(delivery);
        assertEquals(NotificationChannel.SMS, delivery.getChannel());
        assertEquals(NotificationStatus.DELIVERED, delivery.getStatus());
        assertTrue(delivery.getProviderMessageId().startsWith("SM"));
    }
}
