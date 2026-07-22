package com.riseup.auth.dto.response;

public record AuthResponse(
    String accessToken,
    String refreshToken,
    String tokenType
) {}
