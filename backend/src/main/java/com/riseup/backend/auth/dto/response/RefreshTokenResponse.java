package com.riseup.backend.auth.dto.response;

public record RefreshTokenResponse(
    String accessToken,
    String tokenType
) {}
