package com.riseup.backend.email;

import com.riseup.backend.auth.domain.User;
import com.riseup.backend.auth.repository.UserRepository;
import com.riseup.backend.email.controller.AdminEmailController;
import com.riseup.backend.email.domain.EmailLog;
import com.riseup.backend.email.domain.EmailType;
import com.riseup.backend.email.domain.EmailStatus;
import com.riseup.backend.email.repository.EmailLogRepository;
import com.riseup.backend.email.service.EmailService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.time.Instant;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class AdminEmailControllerTests {

    @Mock
    private EmailLogRepository emailLogRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private EmailService emailService;

    @InjectMocks
    private AdminEmailController adminEmailController;

    private User user;

    @BeforeEach
    void setUp() {
        user = User.builder()
                .id(UUID.randomUUID())
                .email("test@riseup.com")
                .build();
    }

    @Test
    void testGetEmailLogs() {
        EmailLog log = EmailLog.builder()
                .id(1L)
                .user(user)
                .recipientEmail("test@riseup.com")
                .subject("Test Subject")
                .templateName("welcome")
                .emailType(EmailType.WELCOME)
                .status(EmailStatus.SENT)
                .durationMs(100L)
                .retryCount(0)
                .sentAt(Instant.now())
                .build();

        Page<EmailLog> page = new PageImpl<>(List.of(log), PageRequest.of(0, 10), 1);
        when(emailLogRepository.findAllByOrderByCreatedAtDesc(any(Pageable.class))).thenReturn(page);

        var response = adminEmailController.getEmailLogs(PageRequest.of(0, 10));

        assertNotNull(response);
        assertEquals(200, response.getStatusCode().value());
        assertEquals(1, response.getBody().data().getTotalElements());
        assertEquals("test@riseup.com", response.getBody().data().getContent().get(0).recipientEmail());
    }

    @Test
    void testGetStatistics() {
        when(emailLogRepository.countByStatus(EmailStatus.SENT)).thenReturn(10L);
        when(emailLogRepository.countByStatus(EmailStatus.FAILED)).thenReturn(2L);
        when(emailLogRepository.countByStatus(EmailStatus.PENDING)).thenReturn(1L);
        when(emailLogRepository.countByRetryCountGreaterThan(0)).thenReturn(3L);
        when(emailLogRepository.getAverageSendTime()).thenReturn(150.0);

        var response = adminEmailController.getStatistics();

        assertNotNull(response);
        assertEquals(200, response.getStatusCode().value());
        assertEquals(10L, response.getBody().data().totalSent());
        assertEquals(2L, response.getBody().data().totalFailed());
        assertEquals(1L, response.getBody().data().totalPending());
        assertEquals(3L, response.getBody().data().totalRetries());
        assertEquals(150.0, response.getBody().data().averageSendTimeMs());
    }

    @Test
    void testSendTestEmail() {
        when(userRepository.findByEmailAndDeletedFalse("test@riseup.com")).thenReturn(Optional.of(user));

        var response = adminEmailController.sendTestEmail("test@riseup.com");

        assertNotNull(response);
        assertEquals(200, response.getStatusCode().value());
        verify(emailService, times(1)).sendVerificationEmail(user, "999999");
    }
}
