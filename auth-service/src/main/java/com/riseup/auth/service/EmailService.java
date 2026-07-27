package com.riseup.auth.service;

import com.riseup.auth.domain.User;

public interface EmailService {
    void sendWelcomeEmail(User user);
    void sendVerificationEmail(User user, String otp);
    void sendPasswordResetEmail(User user, String otp);
    void sendPasswordResetSuccessEmail(User user);
    void sendAccountSuspendedEmail(User user, String reason);
    void retryFailedEmails();
    void sendEmail() throws jakarta.mail.MessagingException;
}
