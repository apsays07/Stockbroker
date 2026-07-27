package com.riseup.auth.service;

import com.riseup.auth.domain.User;
import com.riseup.auth.domain.EmailVerification;
import com.riseup.auth.domain.OTPPurpose;

public interface OtpService {
    EmailVerification generateOtp(User user, OTPPurpose purpose);
    boolean verifyOtp(User user, String plainOtp, OTPPurpose purpose);
    void invalidatePreviousOtps(User user, OTPPurpose purpose);
}
