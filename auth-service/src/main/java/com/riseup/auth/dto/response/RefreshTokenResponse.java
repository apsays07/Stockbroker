package com.riseup.auth.dto.response;

public record RefreshTokenResponse(
    String accessToken,
    String refreshToken,
    String tokenType
) {}
