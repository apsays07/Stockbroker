package com.riseup.notification.provider;

import com.riseup.notification.dto.NotificationDTO;
import com.riseup.notification.entity.Notification;
import com.riseup.notification.entity.NotificationDelivery;
import com.riseup.notification.entity.enums.NotificationCategory;
import com.riseup.notification.entity.enums.NotificationChannel;
import com.riseup.notification.entity.enums.NotificationPriority;
import com.riseup.notification.entity.enums.NotificationStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.messaging.simp.SimpMessagingTemplate;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

class WebSocketDeliveryProviderTests {

    @Mock
    private SimpMessagingTemplate messagingTemplate;

    @InjectMocks
    private WebSocketDeliveryProvider webSocketDeliveryProvider;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testSendWebSocketSuccess() {
        UUID userId = UUID.randomUUID();
        Notification notification = Notification.builder()
                .id(4L)
                .userId(userId)
                .recipient(userId.toString())
                .subject("In-App Alert")
                .content("Portfolio balance updated")
                .channel(NotificationChannel.IN_APP)
                .category(NotificationCategory.PORTFOLIO)
                .priority(NotificationPriority.NORMAL)
                .notificationSequence(5L)
                .build();

        NotificationDelivery delivery = webSocketDeliveryProvider.send(notification);

        assertNotNull(delivery);
        assertEquals(NotificationChannel.IN_APP, delivery.getChannel());
        assertEquals(NotificationStatus.DELIVERED, delivery.getStatus());
        verify(messagingTemplate, times(1)).convertAndSend(eq("/topic/notifications/" + userId), (Object) any(NotificationDTO.class));
    }
}
