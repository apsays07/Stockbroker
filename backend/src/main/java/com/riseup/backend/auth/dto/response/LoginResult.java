package com.riseup.backend.auth.dto.response;

public record LoginResult(
    UserResponse userResponse,
    String accessToken,
    String refreshToken
) {}
