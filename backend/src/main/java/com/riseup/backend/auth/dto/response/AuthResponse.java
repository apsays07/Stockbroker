package com.riseup.backend.auth.dto.response;

public record AuthResponse(
    String accessToken,
    String refreshToken,
    String tokenType
) {}
