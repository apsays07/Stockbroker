package com.riseup.auth.dto.response;

import com.riseup.auth.domain.OTPPurpose;
import java.time.Instant;

public record MobileOtpResponse(
    String phoneNumber,
    OTPPurpose purpose,
    Instant lastSentAt
) {}
