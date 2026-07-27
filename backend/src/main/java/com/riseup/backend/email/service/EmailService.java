package com.riseup.backend.email.service;

import com.riseup.backend.auth.domain.User;
import com.riseup.backend.orders.domain.Order;

import java.math.BigDecimal;

public interface EmailService {
    void sendWelcomeEmail(User user);
    void sendVerificationEmail(User user, String otp);
    void sendPasswordResetEmail(User user, String otp);
    void sendPasswordResetSuccessEmail(User user);
    void sendOrderConfirmationEmail(User user, Order order);
    void sendOrderCancelledEmail(User user, Order order);
    void sendWalletDepositEmail(User user, BigDecimal amount);
    void sendWalletWithdrawalEmail(User user, BigDecimal amount);
    void sendPriceAlertEmail(User user, String symbol, BigDecimal targetPrice, BigDecimal currentPrice);
    void sendAccountSuspendedEmail(User user, String reason);
    
    // Scheduled retry runner
    void retryFailedEmails();

    // SMTP test email sender
    void sendEmail() throws jakarta.mail.MessagingException;
}
