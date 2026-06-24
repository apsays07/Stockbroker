package com.riseup.backend.auth.service;

import com.riseup.backend.auth.dto.request.LoginRequest;
import com.riseup.backend.auth.dto.request.RegisterRequest;
import com.riseup.backend.auth.dto.response.LoginResult;
import com.riseup.backend.auth.dto.response.RefreshResult;
import com.riseup.backend.auth.dto.response.UserResponse;

import java.util.UUID;

public interface AuthService {
    UserResponse register(RegisterRequest request);
    LoginResult login(LoginRequest request);
    RefreshResult refresh(String refreshToken);
    void logout(String refreshToken, UUID userId);
    UserResponse getCurrentUser(UUID userId);
}
