package com.riseup.auth.service.impl;

import com.riseup.auth.config.MailRetryProperties;
import com.riseup.auth.domain.EmailLog;
import com.riseup.auth.domain.EmailStatus;
import com.riseup.auth.domain.EmailType;
import com.riseup.auth.domain.User;
import com.riseup.auth.repository.EmailLogRepository;
import com.riseup.auth.service.EmailService;
import jakarta.mail.internet.MimeMessage;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.thymeleaf.context.Context;
import org.thymeleaf.spring6.SpringTemplateEngine;

import java.time.Instant;
import java.util.List;

@Service
@Transactional
public class EmailServiceImpl implements EmailService {

    private final JavaMailSender mailSender;
    private final SpringTemplateEngine templateEngine;
    private final EmailLogRepository emailLogRepository;
    private final MailRetryProperties retryProperties;

    @Value("${mail.from:RiseUp <noreply@riseup.com>}")
    private String fromEmail;

    public EmailServiceImpl(
            JavaMailSender mailSender,
            SpringTemplateEngine templateEngine,
            EmailLogRepository emailLogRepository,
            MailRetryProperties retryProperties) {
        this.mailSender = mailSender;
        this.templateEngine = templateEngine;
        this.emailLogRepository = emailLogRepository;
        this.retryProperties = retryProperties;
    }

    private boolean isEmailAllowed(User user, EmailType type) {
        // Critical security emails bypass all user preferences
        return true;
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
