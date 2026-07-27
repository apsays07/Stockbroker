package com.riseup.auth.service;

import com.riseup.auth.dto.request.*;
import com.riseup.auth.dto.response.*;

import java.util.UUID;

public interface AuthService {
    UserResponse register(RegisterRequest request);
    LoginResponse login(LoginRequest request, String ipAddress, String userAgent);
    RefreshResult refresh(String refreshToken, String ipAddress, String userAgent);
    void logout(String refreshToken, UUID userId);
    UserResponse getCurrentUser(UUID userId);

    LogoutAllResponse logoutAll(UUID userId, String ipAddress);
    ActiveSessionResponse getActiveSessions(UUID userId, String currentTokenHash);
    void revokeSession(UUID userId, Long sessionId, String ipAddress);
    void cleanupExpiredTokens();

    void verifyEmail(VerifyOtpRequest request);
    void forgotPassword(ForgotPasswordRequest request);
    void resetPassword(ResetPasswordRequest request);
    void resendOtp(ResendOtpRequest request);

    void verifyMobileOtp(VerifyMobileOtpRequest request);
    void sendMobileOtp(SendMobileOtpRequest request);
    void resendMobileOtp(ResendMobileOtpRequest request);
    VerificationStatusResponse getVerificationStatus(String email);
    void updateVerificationMethod(UpdateVerificationMethodRequest request);
}
