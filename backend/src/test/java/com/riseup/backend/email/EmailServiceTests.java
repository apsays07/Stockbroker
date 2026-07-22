package com.riseup.backend.email;

import com.riseup.backend.auth.domain.User;
import com.riseup.backend.email.config.MailRetryProperties;
import com.riseup.backend.email.domain.EmailLog;
import com.riseup.backend.email.domain.EmailStatus;
import com.riseup.backend.email.domain.EmailType;
import com.riseup.backend.email.repository.EmailLogRepository;
import com.riseup.backend.email.service.EmailServiceImpl;
import com.riseup.backend.notifications.domain.NotificationPreference;
import com.riseup.backend.notifications.repository.NotificationPreferenceRepository;
import com.riseup.backend.orders.domain.Order;
import com.riseup.backend.marketdata.domain.Stock;
import com.riseup.backend.core.constants.enums.TransactionType;
import com.riseup.backend.core.constants.enums.OrderType;
import jakarta.mail.internet.MimeMessage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mail.javamail.JavaMailSender;
import org.thymeleaf.context.Context;
import org.thymeleaf.spring6.SpringTemplateEngine;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class EmailServiceTests {

    @Mock
    private JavaMailSender mailSender;

    @Mock
    private SpringTemplateEngine templateEngine;

    @Mock
    private EmailLogRepository emailLogRepository;

    @Mock
    private NotificationPreferenceRepository preferenceRepository;

    @Mock
    private MailRetryProperties retryProperties;

    @InjectMocks
    private EmailServiceImpl emailService;

    private User user;
    private MimeMessage mimeMessage;

    @BeforeEach
    void setUp() {
        user = User.builder()
                .id(UUID.randomUUID())
                .email("test@riseup.com")
                .firstName("John")
                .lastName("Doe")
                .enabled(false)
                .build();
        jakarta.mail.Session session = jakarta.mail.Session.getInstance(new java.util.Properties());
        mimeMessage = new jakarta.mail.internet.MimeMessage(session);
        org.springframework.test.util.ReflectionTestUtils.setField(emailService, "fromEmail", "noreply@riseup.com");
    }

    @Test
    void testSendVerificationEmail_BypassesPreference() throws Exception {
        // Verification is critical, always sent regardless of user preference setting
        when(emailLogRepository.save(any(EmailLog.class))).thenAnswer(i -> i.getArgument(0));
        when(mailSender.createMimeMessage()).thenReturn(mimeMessage);
        when(templateEngine.process(eq("email/verify-email"), any(Context.class))).thenReturn("HTML Code");

        emailService.sendVerificationEmail(user, "123456");

        verify(mailSender, times(1)).send(any(MimeMessage.class));
        verify(emailLogRepository, times(2)).save(any(EmailLog.class)); // 1 for pending, 1 for final outcome
    }

    @Test
    void testSendOrderEmail_SkipIfPreferenceDisabled() {
        NotificationPreference pref = NotificationPreference.builder()
                .user(user)
                .emailEnabled(true)
                .orderNotifications(false) // disabled!
                .build();

        when(preferenceRepository.findByUserId(user.getId())).thenReturn(Optional.of(pref));

        Stock stock = Stock.builder().symbol("AAPL").currentPrice(BigDecimal.TEN).build();
        Order order = Order.builder()
                .orderReference("REF")
                .stock(stock)
                .quantity(10)
                .transactionType(TransactionType.BUY)
                .orderType(OrderType.MARKET)
                .totalAmount(BigDecimal.TEN)
                .build();

        emailService.sendOrderConfirmationEmail(user, order);

        // Verify that the email is never compiled or sent
        verify(mailSender, never()).send(any(MimeMessage.class));
        verify(emailLogRepository, never()).save(any(EmailLog.class));
    }

    @Test
    void testRetryFailedEmails() {
        EmailLog failedLog = EmailLog.builder()
                .id(1L)
                .user(user)
                .recipientEmail("test@riseup.com")
                .subject("Retry Subject")
                .templateName("welcome")
                .emailType(EmailType.WELCOME)
                .status(EmailStatus.FAILED)
                .retryCount(0)
                .build();

        when(retryProperties.getMaxAttempts()).thenReturn(3);
        when(emailLogRepository.findByStatusAndRetryCountLessThan(EmailStatus.FAILED, 3))
                .thenReturn(List.of(failedLog));
        when(mailSender.createMimeMessage()).thenReturn(mimeMessage);
        when(templateEngine.process(eq("email/welcome"), any(Context.class))).thenReturn("Welcome HTML");

        emailService.retryFailedEmails();

        verify(mailSender, times(1)).send(any(MimeMessage.class));
        verify(emailLogRepository, times(2)).save(any(EmailLog.class)); // Incremented count save + outcome save
    }
}
