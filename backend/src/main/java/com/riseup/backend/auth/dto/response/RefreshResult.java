package com.riseup.backend.auth.dto.response;

public record RefreshResult(
    String accessToken,
    String refreshToken
) {}
