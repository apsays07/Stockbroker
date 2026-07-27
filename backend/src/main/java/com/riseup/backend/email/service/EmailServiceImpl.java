package com.riseup.backend.email.service;

import com.riseup.backend.auth.domain.User;
import com.riseup.backend.email.config.MailRetryProperties;
import com.riseup.backend.email.domain.EmailLog;
import com.riseup.backend.email.domain.EmailStatus;
import com.riseup.backend.email.domain.EmailType;
import com.riseup.backend.email.repository.EmailLogRepository;
import com.riseup.backend.notifications.domain.NotificationPreference;
import com.riseup.backend.notifications.repository.NotificationPreferenceRepository;
import com.riseup.backend.orders.domain.Order;
import jakarta.mail.internet.MimeMessage;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.thymeleaf.context.Context;
import org.thymeleaf.spring6.SpringTemplateEngine;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class EmailServiceImpl implements EmailService {

    private final JavaMailSender mailSender;
    private final SpringTemplateEngine templateEngine;
    private final EmailLogRepository emailLogRepository;
    private final NotificationPreferenceRepository preferenceRepository;
    private final MailRetryProperties retryProperties;

    @Value("${mail.from:RiseUp <noreply@riseup.com>}")
    private String fromEmail;

    public EmailServiceImpl(
            JavaMailSender mailSender,
            SpringTemplateEngine templateEngine,
            EmailLogRepository emailLogRepository,
            NotificationPreferenceRepository preferenceRepository,
            MailRetryProperties retryProperties) {
        this.mailSender = mailSender;
        this.templateEngine = templateEngine;
        this.emailLogRepository = emailLogRepository;
        this.preferenceRepository = preferenceRepository;
        this.retryProperties = retryProperties;
    }

    private boolean isEmailAllowed(User user, EmailType type) {
        // Critical security emails bypass all user preferences
        if (type == EmailType.WELCOME ||
            type == EmailType.VERIFY_EMAIL ||
            type == EmailType.PASSWORD_RESET ||
            type == EmailType.PASSWORD_RESET_SUCCESS ||
            type == EmailType.ACCOUNT_SUSPENDED) {
            return true;
        }

        Optional<NotificationPreference> prefOpt = preferenceRepository.findByUserId(user.getId());
        if (prefOpt.isEmpty()) {
            return true; // Defaults to enabled if preference record not initialized
        }
        NotificationPreference pref = prefOpt.get();
        if (!pref.isEmailEnabled()) {
            return false;
        }

        return switch (type) {
            case ORDER_CONFIRMATION, ORDER_CANCELLED -> pref.isOrderNotifications();
            case WALLET_DEPOSIT, WALLET_WITHDRAW -> pref.isWalletNotifications();
            case PRICE_ALERT -> pref.isPriceAlertNotifications();
            default -> true;
        };
    }

    private EmailLog createPendingLog(User user, String recipient, String subject, String template, EmailType type) {
        EmailLog log = EmailLog.builder()
                .user(user)
                .recipientEmail(recipient)
                .subject(subject)
                .templateName(template)
                .emailType(type)
                .status(EmailStatus.PENDING)
                .retryCount(0)
                .build();
        return emailLogRepository.save(log);
    }

    private void executeSend(EmailLog log, Context thymeleafContext) {
        long startTime = System.currentTimeMillis();
        try {
            String htmlBody = templateEngine.process("email/" + log.getTemplateName(), thymeleafContext);

            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            helper.setFrom(fromEmail);
            helper.setTo(log.getRecipientEmail());
            helper.setSubject(log.getSubject());
            helper.setText(htmlBody, true);

            mailSender.send(message);

            log.setStatus(EmailStatus.SENT);
            log.setSentAt(Instant.now());
            log.setFailureReason(null);
        } catch (Exception e) {
            log.setStatus(EmailStatus.FAILED);
            log.setFailureReason(e.getMessage() != null ? e.getMessage() : e.getClass().getSimpleName());
        } finally {
            log.setDurationMs(System.currentTimeMillis() - startTime);
            emailLogRepository.save(log);
        }
    }

    @Override
    @Async
    public void sendWelcomeEmail(User user) {
        if (!isEmailAllowed(user, EmailType.WELCOME)) return;
        EmailLog log = createPendingLog(user, user.getEmail(), "Welcome to RiseUp Brokerage", "welcome", EmailType.WELCOME);
        Context context = new Context();
        context.setVariable("name", user.getFullName().trim().isEmpty() ? user.getEmail() : user.getFullName());
        executeSend(log, context);
    }

    @Override
    @Async
    public void sendVerificationEmail(User user, String otp) {
        if (!isEmailAllowed(user, EmailType.VERIFY_EMAIL)) return;
        EmailLog log = createPendingLog(user, user.getEmail(), "Verify Your Email - RiseUp", "verify-email", EmailType.VERIFY_EMAIL);
        Context context = new Context();
        context.setVariable("otp", otp);
        executeSend(log, context);
    }

    @Override
    @Async
    public void sendPasswordResetEmail(User user, String otp) {
        if (!isEmailAllowed(user, EmailType.PASSWORD_RESET)) return;
        EmailLog log = createPendingLog(user, user.getEmail(), "Password Reset Request - RiseUp", "forgot-password", EmailType.PASSWORD_RESET);
        Context context = new Context();
        context.setVariable("otp", otp);
        executeSend(log, context);
    }

    @Override
    @Async
    public void sendPasswordResetSuccessEmail(User user) {
        if (!isEmailAllowed(user, EmailType.PASSWORD_RESET_SUCCESS)) return;
        EmailLog log = createPendingLog(user, user.getEmail(), "Password Reset Successful", "password-reset-success", EmailType.PASSWORD_RESET_SUCCESS);
        Context context = new Context();
        context.setVariable("name", user.getFullName().trim().isEmpty() ? user.getEmail() : user.getFullName());
        executeSend(log, context);
    }

    @Override
    @Async
    public void sendOrderConfirmationEmail(User user, Order order) {
        if (!isEmailAllowed(user, EmailType.ORDER_CONFIRMATION)) return;
        EmailLog log = createPendingLog(user, user.getEmail(), "Order Execution Receipt", "order-confirmation", EmailType.ORDER_CONFIRMATION);
        Context context = new Context();
        context.setVariable("name", user.getFullName().trim().isEmpty() ? user.getEmail() : user.getFullName());
        context.setVariable("orderReference", order.getOrderReference());
        context.setVariable("symbol", order.getStock().getSymbol());
        context.setVariable("transactionType", order.getTransactionType().name());
        context.setVariable("quantity", order.getQuantity());
        context.setVariable("totalAmount", order.getTotalAmount());
        executeSend(log, context);
    }

    @Override
    @Async
    public void sendOrderCancelledEmail(User user, Order order) {
        if (!isEmailAllowed(user, EmailType.ORDER_CANCELLED)) return;
        EmailLog log = createPendingLog(user, user.getEmail(), "Order Cancelled Notice", "order-cancelled", EmailType.ORDER_CANCELLED);
        Context context = new Context();
        context.setVariable("name", user.getFullName().trim().isEmpty() ? user.getEmail() : user.getFullName());
        context.setVariable("orderReference", order.getOrderReference());
        context.setVariable("symbol", order.getStock().getSymbol());
        context.setVariable("transactionType", order.getTransactionType().name());
        context.setVariable("quantity", order.getQuantity());
        executeSend(log, context);
    }

    @Override
    @Async
    public void sendWalletDepositEmail(User user, BigDecimal amount) {
        if (!isEmailAllowed(user, EmailType.WALLET_DEPOSIT)) return;
        EmailLog log = createPendingLog(user, user.getEmail(), "Deposit Receipt - RiseUp Wallet", "wallet-deposit", EmailType.WALLET_DEPOSIT);
        Context context = new Context();
        context.setVariable("name", user.getFullName().trim().isEmpty() ? user.getEmail() : user.getFullName());
        context.setVariable("amount", amount);
        executeSend(log, context);
    }

    @Override
    @Async
    public void sendWalletWithdrawalEmail(User user, BigDecimal amount) {
        if (!isEmailAllowed(user, EmailType.WALLET_WITHDRAW)) return;
        EmailLog log = createPendingLog(user, user.getEmail(), "Withdrawal Receipt - RiseUp Wallet", "wallet-withdraw", EmailType.WALLET_WITHDRAW);
        Context context = new Context();
        context.setVariable("name", user.getFullName().trim().isEmpty() ? user.getEmail() : user.getFullName());
        context.setVariable("amount", amount);
        executeSend(log, context);
    }

    @Override
    @Async
    public void sendPriceAlertEmail(User user, String symbol, BigDecimal targetPrice, BigDecimal currentPrice) {
        if (!isEmailAllowed(user, EmailType.PRICE_ALERT)) return;
        EmailLog log = createPendingLog(user, user.getEmail(), "Price Alert Triggered - " + symbol, "price-alert", EmailType.PRICE_ALERT);
        Context context = new Context();
        context.setVariable("name", user.getFullName().trim().isEmpty() ? user.getEmail() : user.getFullName());
        context.setVariable("symbol", symbol);
        context.setVariable("targetPrice", targetPrice);
        context.setVariable("currentPrice", currentPrice);
        executeSend(log, context);
    }

    @Override
    @Async
    public void sendAccountSuspendedEmail(User user, String reason) {
        if (!isEmailAllowed(user, EmailType.ACCOUNT_SUSPENDED)) return;
        EmailLog log = createPendingLog(user, user.getEmail(), "RiseUp Account Suspended Notification", "account-suspended", EmailType.ACCOUNT_SUSPENDED);
        Context context = new Context();
        context.setVariable("name", user.getFullName().trim().isEmpty() ? user.getEmail() : user.getFullName());
        context.setVariable("reason", reason);
        executeSend(log, context);
    }

    @Override
    public void retryFailedEmails() {
        int maxRetries = retryProperties.getMaxAttempts();
        List<EmailLog> failedLogs = emailLogRepository.findByStatusAndRetryCountLessThan(EmailStatus.FAILED, maxRetries);
        for (EmailLog log : failedLogs) {
            log.setRetryCount(log.getRetryCount() + 1);
            emailLogRepository.save(log);

            Context context = new Context();
            // Fill standard variables based on template/type
            if (log.getUser() != null) {
                User user = log.getUser();
                context.setVariable("name", user.getFullName().trim().isEmpty() ? user.getEmail() : user.getFullName());
            }

            executeSend(log, context);
        }
    }

    @Override
    public void sendEmail() throws jakarta.mail.MessagingException {
        MimeMessage message = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
        helper.setFrom(fromEmail);
        helper.setTo("receiver@gmail.com");
        helper.setSubject("Testing SMTP");
        helper.setText("SMTP is working!");
        mailSender.send(message);
    }
}
