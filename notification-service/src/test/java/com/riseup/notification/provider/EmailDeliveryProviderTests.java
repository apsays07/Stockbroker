package com.riseup.notification.provider;

import com.riseup.notification.entity.Notification;
import com.riseup.notification.entity.NotificationDelivery;
import com.riseup.notification.entity.enums.NotificationChannel;
import com.riseup.notification.entity.enums.NotificationStatus;
import jakarta.mail.internet.MimeMessage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.mail.javamail.JavaMailSender;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class EmailDeliveryProviderTests {

    @Mock
    private JavaMailSender mailSender;

    @Mock
    private MimeMessage mimeMessage;

    @InjectMocks
    private EmailDeliveryProvider emailDeliveryProvider;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        when(mailSender.createMimeMessage()).thenReturn(mimeMessage);
    }

    @Test
    void testSendEmailSuccess() {
        Notification notification = Notification.builder()
                .id(1L)
                .userId(UUID.randomUUID())
                .recipient("test@riseup.com")
                .subject("Test Subject")
                .content("Test Body")
                .channel(NotificationChannel.EMAIL)
                .build();

        NotificationDelivery delivery = emailDeliveryProvider.send(notification);

        assertNotNull(delivery);
        assertEquals(NotificationChannel.EMAIL, delivery.getChannel());
        assertEquals(NotificationStatus.DELIVERED, delivery.getStatus());
        verify(mailSender, times(1)).send(any(MimeMessage.class));
    }
}
