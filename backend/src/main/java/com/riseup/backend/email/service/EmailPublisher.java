package com.riseup.backend.email.service;

import com.riseup.backend.auth.domain.User;
import com.riseup.backend.orders.domain.Order;

import java.math.BigDecimal;

public interface EmailPublisher {
    void publishWelcomeEmail(User user);
    void publishVerificationEmail(User user, String otp);
    void publishPasswordResetEmail(User user, String otp);
    void publishPasswordResetSuccessEmail(User user);
    void publishOrderConfirmationEmail(User user, Order order);
    void publishOrderCancelledEmail(User user, Order order);
    void publishWalletDepositEmail(User user, BigDecimal amount);
    void publishWalletWithdrawalEmail(User user, BigDecimal amount);
    void publishPriceAlertEmail(User user, String symbol, BigDecimal targetPrice, BigDecimal currentPrice);
    void publishAccountSuspendedEmail(User user, String reason);
}
