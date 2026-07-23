package com.riseup.notification.provider;

import com.riseup.notification.entity.Notification;
import com.riseup.notification.entity.NotificationDelivery;
import com.riseup.notification.entity.enums.NotificationChannel;
import com.riseup.notification.entity.enums.NotificationStatus;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class PushDeliveryProviderTests {

    private final PushDeliveryProvider pushDeliveryProvider = new PushDeliveryProvider();

    @Test
    void testSendPushSuccess() {
        Notification notification = Notification.builder()
                .id(3L)
                .userId(UUID.randomUUID())
                .recipient("fcm-device-token")
                .subject("Trade Executed")
                .content("AAPL order filled")
                .channel(NotificationChannel.PUSH)
                .build();

        NotificationDelivery delivery = pushDeliveryProvider.send(notification);

        assertNotNull(delivery);
        assertEquals(NotificationChannel.PUSH, delivery.getChannel());
        assertEquals(NotificationStatus.DELIVERED, delivery.getStatus());
        assertTrue(delivery.getProviderMessageId().contains("projects/riseup/messages"));
    }
}
