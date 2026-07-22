package com.riseup.auth.dto.response;

import java.time.Instant;

public record EmailVerificationResponse(
    String email,
    boolean verified,
    Instant verifiedAt,
    String message
) {}
