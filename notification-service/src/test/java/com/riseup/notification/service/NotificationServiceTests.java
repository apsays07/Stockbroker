package com.riseup.notification.service;

import com.riseup.notification.audit.NotificationAuditService;
import com.riseup.notification.dispatcher.NotificationDispatcher;
import com.riseup.notification.dto.NotificationDTO;
import com.riseup.notification.dto.NotificationRequest;
import com.riseup.notification.entity.Notification;
import com.riseup.notification.entity.enums.NotificationCategory;
import com.riseup.notification.entity.enums.NotificationChannel;
import com.riseup.notification.entity.enums.NotificationPriority;
import com.riseup.notification.entity.enums.NotificationStatus;
import com.riseup.notification.mapper.NotificationMapper;
import com.riseup.notification.outbox.OutboxService;
import com.riseup.notification.repository.NotificationRepository;
import com.riseup.notification.service.impl.NotificationServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class NotificationServiceTests {

    @Mock
    private NotificationDispatcher notificationDispatcher;

    @Mock
    private NotificationRepository notificationRepository;

    @Mock
    private NotificationMapper notificationMapper;

    @Mock
    private OutboxService outboxService;

    @Mock
    private NotificationAuditService auditService;

    @InjectMocks
    private NotificationServiceImpl notificationService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testSendNotificationSuccess() {
        UUID userId = UUID.randomUUID();
        NotificationRequest request = NotificationRequest.builder()
                .userId(userId)
                .channel("IN_APP")
                .category("ORDER")
                .priority("HIGH")
                .templateKey("ORDER_EXECUTED")
                .build();

        Notification notification = Notification.builder()
                .id(100L)
                .tenantId("riseup-enterprise")
                .userId(userId)
                .recipient(userId.toString())
                .channel(NotificationChannel.IN_APP)
                .category(NotificationCategory.ORDER)
                .priority(NotificationPriority.HIGH)
                .subject("Order Executed")
                .content("Your order executed")
                .status(NotificationStatus.DELIVERED)
                .build();

        NotificationDTO expectedDTO = NotificationDTO.builder()
                .id(100L)
                .userId(userId)
                .channel("IN_APP")
                .status("DELIVERED")
                .build();

        when(notificationDispatcher.dispatch(any(), any(), eq(userId), any(), eq(NotificationChannel.IN_APP), eq(NotificationCategory.ORDER), eq(NotificationPriority.HIGH), eq("ORDER_EXECUTED"), any()))
                .thenReturn(notification);
        when(notificationMapper.toDTO(notification)).thenReturn(expectedDTO);

        NotificationDTO result = notificationService.sendNotification(request);

        assertNotNull(result);
        assertEquals(100L, result.getId());
        assertEquals("DELIVERED", result.getStatus());
        verify(outboxService, times(1)).saveEvent(eq("Notification"), eq("100"), eq("NotificationSentEvent"), any());
    }

    @Test
    void testMarkAsReadSuccess() {
        UUID userId = UUID.randomUUID();
        Notification notification = Notification.builder()
                .id(100L)
                .userId(userId)
                .readStatus(false)
                .notificationSequence(1L)
                .build();

        NotificationDTO dto = NotificationDTO.builder()
                .id(100L)
                .readStatus(true)
                .build();

        when(notificationRepository.findById(100L)).thenReturn(Optional.of(notification));
        when(notificationRepository.save(any(Notification.class))).thenReturn(notification);
        when(notificationMapper.toDTO(notification)).thenReturn(dto);

        NotificationDTO result = notificationService.markAsRead(100L, userId);

        assertNotNull(result);
        assertTrue(result.getReadStatus());
        verify(outboxService, times(1)).saveEvent(eq("Notification"), eq("100"), eq("NotificationReadEvent"), any());
    }
}
