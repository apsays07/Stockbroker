package com.riseup.auth.service;

import com.riseup.auth.domain.User;

public interface EmailPublisher {
    void publishWelcomeEmail(User user);
    void publishVerificationEmail(User user, String otp);
    void publishPasswordResetEmail(User user, String otp);
    void publishPasswordResetSuccessEmail(User user);
    void publishAccountSuspendedEmail(User user, String reason);
}
