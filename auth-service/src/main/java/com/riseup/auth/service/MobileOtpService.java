package com.riseup.auth.service;

import com.riseup.auth.domain.User;
import com.riseup.auth.domain.MobileVerification;
import com.riseup.auth.domain.OTPPurpose;

public interface MobileOtpService {
    MobileVerification generateOtp(User user, OTPPurpose purpose);
    void verifyOtp(User user, String plainOtp, OTPPurpose purpose);
    MobileVerification resendOtp(User user, OTPPurpose purpose);
}
