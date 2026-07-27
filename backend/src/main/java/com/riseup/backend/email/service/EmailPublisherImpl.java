package com.riseup.backend.email.service;

import com.riseup.backend.auth.domain.User;
import com.riseup.backend.kafka.event.EmailNotificationEvent;
import com.riseup.backend.kafka.service.KafkaEventPublisher;
import com.riseup.backend.orders.domain.Order;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Map;

@Service
@Primary
public class EmailPublisherImpl implements EmailPublisher {

    private final EmailService emailService;
    private final KafkaEventPublisher kafkaEventPublisher;

    @Value("${app.kafka.enabled:false}")
    private boolean kafkaEnabled;

    public EmailPublisherImpl(EmailService emailService, KafkaEventPublisher kafkaEventPublisher) {
        this.emailService = emailService;
        this.kafkaEventPublisher = kafkaEventPublisher;
    }

    @Override
    public void publishWelcomeEmail(User user) {
        if (kafkaEnabled) {
            kafkaEventPublisher.publish(EmailNotificationEvent.builder()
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
        if (kafkaEnabled) {
            kafkaEventPublisher.publish(EmailNotificationEvent.builder()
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
        if (kafkaEnabled) {
            kafkaEventPublisher.publish(EmailNotificationEvent.builder()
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
        if (kafkaEnabled) {
            kafkaEventPublisher.publish(EmailNotificationEvent.builder()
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
    public void publishOrderConfirmationEmail(User user, Order order) {
        if (kafkaEnabled) {
            kafkaEventPublisher.publish(EmailNotificationEvent.builder()
                    .userId(user.getId())
                    .eventType("notification.email")
                    .recipient(user.getEmail())
                    .subject("Order Placed Successfully")
                    .templateName("ORDER_CONFIRMATION")
                    .templateVariables(Map.of("name", user.getFirstName() + " " + user.getLastName(), "symbol", order.getStock().getSymbol(), "quantity", order.getQuantity()))
                    .build());
        } else {
            emailService.sendOrderConfirmationEmail(user, order);
        }
    }

    @Override
    public void publishOrderCancelledEmail(User user, Order order) {
        if (kafkaEnabled) {
            kafkaEventPublisher.publish(EmailNotificationEvent.builder()
                    .userId(user.getId())
                    .eventType("notification.email")
                    .recipient(user.getEmail())
                    .subject("Order Cancelled")
                    .templateName("ORDER_CANCELLED")
                    .templateVariables(Map.of("name", user.getFirstName() + " " + user.getLastName(), "symbol", order.getStock().getSymbol(), "quantity", order.getQuantity()))
                    .build());
        } else {
            emailService.sendOrderCancelledEmail(user, order);
        }
    }

    @Override
    public void publishWalletDepositEmail(User user, BigDecimal amount) {
        if (kafkaEnabled) {
            kafkaEventPublisher.publish(EmailNotificationEvent.builder()
                    .userId(user.getId())
                    .eventType("notification.email")
                    .recipient(user.getEmail())
                    .subject("Deposit Confirmed")
                    .templateName("WALLET_DEPOSIT")
                    .templateVariables(Map.of("name", user.getFirstName() + " " + user.getLastName(), "amount", amount))
                    .build());
        } else {
            emailService.sendWalletDepositEmail(user, amount);
        }
    }

    @Override
    public void publishWalletWithdrawalEmail(User user, BigDecimal amount) {
        if (kafkaEnabled) {
            kafkaEventPublisher.publish(EmailNotificationEvent.builder()
                    .userId(user.getId())
                    .eventType("notification.email")
                    .recipient(user.getEmail())
                    .subject("Withdrawal Complete")
                    .templateName("WALLET_WITHDRAWAL")
                    .templateVariables(Map.of("name", user.getFirstName() + " " + user.getLastName(), "amount", amount))
                    .build());
        } else {
            emailService.sendWalletWithdrawalEmail(user, amount);
        }
    }

    @Override
    public void publishPriceAlertEmail(User user, String symbol, BigDecimal targetPrice, BigDecimal currentPrice) {
        if (kafkaEnabled) {
            kafkaEventPublisher.publish(EmailNotificationEvent.builder()
                    .userId(user.getId())
                    .eventType("notification.email")
                    .recipient(user.getEmail())
                    .subject("Price Alert Triggered")
                    .templateName("PRICE_ALERT")
                    .templateVariables(Map.of("name", user.getFirstName() + " " + user.getLastName(), "symbol", symbol, "targetPrice", targetPrice, "currentPrice", currentPrice))
                    .build());
        } else {
            emailService.sendPriceAlertEmail(user, symbol, targetPrice, currentPrice);
        }
    }

    @Override
    public void publishAccountSuspendedEmail(User user, String reason) {
        if (kafkaEnabled) {
            kafkaEventPublisher.publish(EmailNotificationEvent.builder()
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
