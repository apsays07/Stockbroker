package com.riseup.auth.dto.response;

public record VerificationStatusResponse(
    boolean emailVerified,
    boolean mobileVerified,
    String preferredMethod
) {}
