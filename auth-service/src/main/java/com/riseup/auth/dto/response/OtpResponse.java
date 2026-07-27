package com.riseup.auth.dto.response;

import java.time.Instant;

public record OtpResponse(
    String email,
    String purpose,
    String status,
    Instant expiresAt,
    Instant lastOtpSentAt,
    String message
) {}
