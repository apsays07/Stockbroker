package com.riseup.auth.service.impl;

import com.riseup.auth.domain.User;
import com.riseup.auth.service.EmailPublisher;
import com.riseup.auth.service.EmailService;
import com.riseup.auth.service.KafkaDirectPublisher;
import com.riseup.backend.kafka.event.EmailNotificationEvent;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
@Primary
public class EmailPublisherImpl implements EmailPublisher {

    private final EmailService emailService;

    @Value("${app.kafka.enabled:false}")
    private boolean kafkaEnabled;

    @Autowired(required = false)
    private KafkaDirectPublisher kafkaDirectPublisher;

    public EmailPublisherImpl(EmailService emailService) {
        this.emailService = emailService;
    }

    @Override
    public void publishWelcomeEmail(User user) {
        if (kafkaEnabled && kafkaDirectPublisher != null) {
            kafkaDirectPublisher.publish(EmailNotificationEvent.builder()
                    .userId(user.getId())
                    .eventType("notification.email")
                    .recipient(user.getEmail())
                    .subject("Welcome to RiseUp")
                    .templateName("WELCOME")
                    .templateVariables(Map.of("name", user.getFirstName() + " " + user.getLastName()))
                    .build());
        } else {
            emailService.sendWelcomeEmail(user);
        }
    }

    @Override
    public void publishVerificationEmail(User user, String otp) {
        if (kafkaEnabled && kafkaDirectPublisher != null) {
            kafkaDirectPublisher.publish(EmailNotificationEvent.builder()
                    .userId(user.getId())
                    .eventType("notification.email")
                    .recipient(user.getEmail())
                    .subject("Verify Your Account")
                    .templateName("VERIFICATION")
                    .templateVariables(Map.of("name", user.getFirstName() + " " + user.getLastName(), "otp", otp))
                    .build());
        } else {
            emailService.sendVerificationEmail(user, otp);
        }
    }

    @Override
    public void publishPasswordResetEmail(User user, String otp) {
        if (kafkaEnabled && kafkaDirectPublisher != null) {
            kafkaDirectPublisher.publish(EmailNotificationEvent.builder()
                    .userId(user.getId())
                    .eventType("notification.email")
                    .recipient(user.getEmail())
                    .subject("Reset Your Password")
                    .templateName("PASSWORD_RESET")
                    .templateVariables(Map.of("name", user.getFirstName() + " " + user.getLastName(), "otp", otp))
                    .build());
        } else {
            emailService.sendPasswordResetEmail(user, otp);
        }
    }

    @Override
    public void publishPasswordResetSuccessEmail(User user) {
        if (kafkaEnabled && kafkaDirectPublisher != null) {
            kafkaDirectPublisher.publish(EmailNotificationEvent.builder()
                    .userId(user.getId())
                    .eventType("notification.email")
                    .recipient(user.getEmail())
                    .subject("Password Reset Successful")
                    .templateName("PASSWORD_RESET_SUCCESS")
                    .templateVariables(Map.of("name", user.getFirstName() + " " + user.getLastName()))
                    .build());
        } else {
            emailService.sendPasswordResetSuccessEmail(user);
        }
    }

    @Override
    public void publishAccountSuspendedEmail(User user, String reason) {
        if (kafkaEnabled && kafkaDirectPublisher != null) {
            kafkaDirectPublisher.publish(EmailNotificationEvent.builder()
                    .userId(user.getId())
                    .eventType("notification.email")
                    .recipient(user.getEmail())
                    .subject("Account Suspended")
                    .templateName("ACCOUNT_SUSPENDED")
                    .templateVariables(Map.of("name", user.getFirstName() + " " + user.getLastName(), "reason", reason))
                    .build());
        } else {
            emailService.sendAccountSuspendedEmail(user, reason);
        }
    }
}
