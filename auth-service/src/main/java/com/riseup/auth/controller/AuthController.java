package com.riseup.auth.controller;

import com.riseup.auth.dto.request.*;
import com.riseup.auth.dto.response.*;
import com.riseup.auth.service.AuthService;
import com.riseup.auth.security.rate.RedisRateLimitService;
import com.riseup.auth.security.model.UserPrincipal;
import com.riseup.backend.core.dto.ApiResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponses;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Duration;
import java.util.HexFormat;
import java.util.UUID;

@RestController
@RequestMapping("/api/auth")
@Tag(name = "Authentication", description = "Endpoints for user authentication and session management")
public class AuthController {

    private final AuthService authService;
    private final RedisRateLimitService redisRateLimitService;

    @Value("${cookie.secure:false}")
    private boolean cookieSecure;

    public AuthController(AuthService authService, RedisRateLimitService redisRateLimitService) {
        this.authService = authService;
        this.redisRateLimitService = redisRateLimitService;
    }

    private String getClientIp(HttpServletRequest request) {
        String xfHeader = request.getHeader("X-Forwarded-For");
        if (xfHeader == null || xfHeader.isBlank()) {
            return request.getRemoteAddr();
        }
        return xfHeader.split(",")[0].trim();
    }

    private String hashToken(String token) {
        if (token == null) {
            return "";
        }
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(token.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException e) {
            return "";
        }
    }

    @PostMapping("/register")
    @Operation(summary = "User Registration", description = "Creates a new user account with default role USER")
    @ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "User successfully registered"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Email or Phone already in use / Validation failed")
    })
    public ResponseEntity<ApiResponse<UserResponse>> register(
            @Valid @RequestBody RegisterRequest request,
            HttpServletRequest httpServletRequest) {
        String ipAddress = getClientIp(httpServletRequest);
        redisRateLimitService.checkRateLimit("register", request.email(), 5, Duration.ofHours(1), ipAddress);
        UserResponse response = authService.register(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(response, "User registered successfully"));
    }

    @PostMapping("/login")
    @Operation(summary = "User Login", description = "Authenticates user and sets access and refresh token cookies")
    @ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Successfully logged in"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Invalid email or password")
    })
    public ResponseEntity<ApiResponse<LoginResponse>> login(
            @Valid @RequestBody LoginRequest request, 
            HttpServletRequest httpServletRequest,
            HttpServletResponse response) {
        
        String ipAddress = getClientIp(httpServletRequest);
        redisRateLimitService.checkRateLimit("login", request.email(), 10, Duration.ofMinutes(15), ipAddress);
        String userAgent = httpServletRequest.getHeader("User-Agent");
        
        LoginResponse loginResponse = authService.login(request, ipAddress, userAgent);
        setCookies(response, loginResponse.accessToken(), loginResponse.refreshToken());
        
        return ResponseEntity.ok(ApiResponse.success(loginResponse, "Login successful"));
    }

    @PostMapping("/refresh")
    @Operation(summary = "Token Refresh", description = "Refreshes access token using the refresh token stored in cookie or request body")
    @ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Token refreshed successfully"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Invalid or expired refresh token")
    })
    public ResponseEntity<ApiResponse<RefreshTokenResponse>> refresh(
            @RequestBody(required = false) RefreshTokenRequest requestBody,
            @CookieValue(value = "refresh_token", required = false) String cookieRefreshToken,
            HttpServletRequest httpServletRequest,
            HttpServletResponse response) {
        
        String token = null;
        if (requestBody != null && requestBody.refreshToken() != null && !requestBody.refreshToken().isBlank()) {
            token = requestBody.refreshToken();
        } else {
            token = cookieRefreshToken;
        }

        String ipAddress = getClientIp(httpServletRequest);
        String userAgent = httpServletRequest.getHeader("User-Agent");

        RefreshResult refreshResult = authService.refresh(token, ipAddress, userAgent);
        setCookies(response, refreshResult.accessToken(), refreshResult.refreshToken());
        
        RefreshTokenResponse responseBody = new RefreshTokenResponse(
                refreshResult.accessToken(),
                refreshResult.refreshToken(),
                "Bearer"
        );
        return ResponseEntity.ok(ApiResponse.success(responseBody, "Token refreshed successfully"));
    }

    @PostMapping("/logout")
    @Operation(summary = "User Logout", description = "Logs out the user and clears cookie tokens")
    @ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Successfully logged out")
    })
    public ResponseEntity<ApiResponse<Void>> logout(
            @CookieValue(value = "refresh_token", required = false) String refreshToken,
            HttpServletResponse response) {
        
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UUID userId = null;
        if (authentication != null && authentication.getPrincipal() instanceof UserPrincipal principal) {
            userId = principal.getId();
        }

        authService.logout(refreshToken, userId);
        clearCookies(response);
        SecurityContextHolder.clearContext();
        
        return ResponseEntity.ok(ApiResponse.emptySuccess("Logged out successfully"));
    }

    @PostMapping("/logout-all")
    @Operation(summary = "Logout from All Devices", description = "Revokes all refresh tokens and logs out from all sessions")
    @ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Successfully logged out from all devices"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Unauthorized")
    })
    public ResponseEntity<ApiResponse<LogoutAllResponse>> logoutAll(
            HttpServletRequest httpServletRequest,
            HttpServletResponse response) {
        
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof UserPrincipal principal)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        String ipAddress = getClientIp(httpServletRequest);
        LogoutAllResponse logoutAllResponse = authService.logoutAll(principal.getId(), ipAddress);
        
        clearCookies(response);
        SecurityContextHolder.clearContext();
        
        return ResponseEntity.ok(ApiResponse.success(logoutAllResponse, "Logged out from all devices successfully"));
    }

    @GetMapping("/sessions")
    @Operation(summary = "Get Active Sessions", description = "Retrieves all active device sessions for the current user")
    @ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Successfully retrieved active sessions"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Unauthorized")
    })
    public ResponseEntity<ApiResponse<ActiveSessionResponse>> getActiveSessions(
            @CookieValue(value = "refresh_token", required = false) String cookieRefreshToken,
            HttpServletRequest httpServletRequest) {
        
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof UserPrincipal principal)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        String currentTokenHash = (cookieRefreshToken != null) ? hashToken(cookieRefreshToken) : "";
        ActiveSessionResponse sessions = authService.getActiveSessions(principal.getId(), currentTokenHash);
        
        return ResponseEntity.ok(ApiResponse.success(sessions, "Active sessions retrieved successfully"));
    }

    @DeleteMapping("/sessions/{sessionId}")
    @Operation(summary = "Revoke Device Session", description = "Force logs out / revokes a specific device session")
    @ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Successfully revoked session"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Unauthorized"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Forbidden")
    })
    public ResponseEntity<ApiResponse<Void>> revokeSession(
            @PathVariable Long sessionId,
            HttpServletRequest httpServletRequest) {
        
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof UserPrincipal principal)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        String ipAddress = getClientIp(httpServletRequest);
        authService.revokeSession(principal.getId(), sessionId, ipAddress);
        
        return ResponseEntity.ok(ApiResponse.emptySuccess("Session revoked successfully"));
    }

    @GetMapping("/me")
    @Operation(summary = "Get Current User", description = "Returns profile details of the currently authenticated user")
    @ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Current user profile details"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "User is not authenticated")
    })
    public ResponseEntity<ApiResponse<UserResponse>> me() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof UserPrincipal principal)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        UserResponse userResponse = authService.getCurrentUser(principal.getId());
        return ResponseEntity.ok(ApiResponse.success(userResponse, "Current user retrieved successfully"));
    }

    private void setCookies(HttpServletResponse response, String accessToken, String refreshToken) {
        ResponseCookie accessCookie = ResponseCookie.from("access_token", accessToken)
                .httpOnly(true)
                .secure(cookieSecure)
                .sameSite("Strict")
                .path("/")
                .maxAge(15 * 60) // 15 minutes
                .build();

        ResponseCookie refreshCookie = ResponseCookie.from("refresh_token", refreshToken)
                .httpOnly(true)
                .secure(cookieSecure)
                .sameSite("Strict")
                .path("/api/auth/refresh")
                .maxAge(7 * 24 * 60 * 60) // 7 days
                .build();

        response.addHeader(HttpHeaders.SET_COOKIE, accessCookie.toString());
        response.addHeader(HttpHeaders.SET_COOKIE, refreshCookie.toString());
    }

    private void clearCookies(HttpServletResponse response) {
        ResponseCookie accessCookie = ResponseCookie.from("access_token", "")
                .httpOnly(true)
                .secure(cookieSecure)
                .sameSite("Strict")
                .path("/")
                .maxAge(0)
                .build();

        ResponseCookie refreshCookie = ResponseCookie.from("refresh_token", "")
                .httpOnly(true)
                .secure(cookieSecure)
                .sameSite("Strict")
                .path("/api/auth/refresh")
                .maxAge(0)
                .build();

        response.addHeader(HttpHeaders.SET_COOKIE, accessCookie.toString());
        response.addHeader(HttpHeaders.SET_COOKIE, refreshCookie.toString());
    }

    @PostMapping("/verify-email")
    @Operation(summary = "Verify Email Address", description = "Verifies email address using the registration OTP code to activate the user account")
    public ResponseEntity<ApiResponse<Void>> verifyEmail(
            @Valid @RequestBody VerifyOtpRequest request,
            HttpServletRequest httpServletRequest) {
        String ipAddress = getClientIp(httpServletRequest);
        redisRateLimitService.checkRateLimit("email-otp", request.email(), 5, Duration.ofHours(1), ipAddress);
        authService.verifyEmail(request);
        return ResponseEntity.ok(ApiResponse.emptySuccess("Email verified successfully. Account is now active."));
    }

    @PostMapping("/forgot-password")
    @Operation(summary = "Request Password Reset OTP", description = "Sends a password reset verification code to the registered email address")
    public ResponseEntity<ApiResponse<Void>> forgotPassword(
            @Valid @RequestBody ForgotPasswordRequest request,
            HttpServletRequest httpServletRequest) {
        String ipAddress = getClientIp(httpServletRequest);
        redisRateLimitService.checkRateLimit("forgot-password", request.email(), 5, Duration.ofHours(1), ipAddress);
        authService.forgotPassword(request);
        return ResponseEntity.ok(ApiResponse.emptySuccess("Password reset verification code sent."));
    }

    @PostMapping("/reset-password")
    @Operation(summary = "Reset Password", description = "Resets user password using the reset OTP code")
    public ResponseEntity<ApiResponse<Void>> resetPassword(
            @Valid @RequestBody ResetPasswordRequest request,
            HttpServletRequest httpServletRequest) {
        String ipAddress = getClientIp(httpServletRequest);
        redisRateLimitService.checkRateLimit("forgot-password", request.email(), 5, Duration.ofHours(1), ipAddress);
        authService.resetPassword(request);
        return ResponseEntity.ok(ApiResponse.emptySuccess("Password has been reset successfully."));
    }

    @PostMapping("/resend-otp")
    @Operation(summary = "Resend OTP Code", description = "Regenerates and resends a pending verification or recovery OTP")
    public ResponseEntity<ApiResponse<Void>> resendOtp(
            @Valid @RequestBody ResendOtpRequest request,
            HttpServletRequest httpServletRequest) {
        String ipAddress = getClientIp(httpServletRequest);
        redisRateLimitService.checkRateLimit("email-otp", request.email(), 5, Duration.ofHours(1), ipAddress);
        authService.resendOtp(request);
        return ResponseEntity.ok(ApiResponse.emptySuccess("OTP resent successfully."));
    }

    @PostMapping("/send-mobile-otp")
    @Operation(summary = "Send Mobile OTP", description = "Sends a new verification OTP code via SMS to the user's phone number")
    public ResponseEntity<ApiResponse<Void>> sendMobileOtp(
            @Valid @RequestBody SendMobileOtpRequest request,
            HttpServletRequest httpServletRequest) {
        String ipAddress = getClientIp(httpServletRequest);
        redisRateLimitService.checkRateLimit("mobile-otp", request.phoneNumber(), 5, Duration.ofHours(1), ipAddress);
        authService.sendMobileOtp(request);
        return ResponseEntity.ok(ApiResponse.emptySuccess("Verification OTP sent successfully."));
    }

    @PostMapping("/verify-mobile-otp")
    @Operation(summary = "Verify Mobile OTP", description = "Validates the mobile OTP code to activate the user account")
    public ResponseEntity<ApiResponse<Void>> verifyMobileOtp(
            @Valid @RequestBody VerifyMobileOtpRequest request,
            HttpServletRequest httpServletRequest) {
        String ipAddress = getClientIp(httpServletRequest);
        redisRateLimitService.checkRateLimit("mobile-otp", request.phoneNumber(), 5, Duration.ofHours(1), ipAddress);
        authService.verifyMobileOtp(request);
        return ResponseEntity.ok(ApiResponse.emptySuccess("Mobile number verified successfully. Account activated."));
    }

    @PostMapping("/resend-mobile-otp")
    @Operation(summary = "Resend Mobile OTP", description = "Regenerates and resends a pending mobile verification OTP")
    public ResponseEntity<ApiResponse<Void>> resendMobileOtp(
            @Valid @RequestBody ResendMobileOtpRequest request,
            HttpServletRequest httpServletRequest) {
        String ipAddress = getClientIp(httpServletRequest);
        redisRateLimitService.checkRateLimit("mobile-otp", request.phoneNumber(), 5, Duration.ofHours(1), ipAddress);
        authService.resendMobileOtp(request);
        return ResponseEntity.ok(ApiResponse.emptySuccess("Mobile OTP code resent successfully."));
    }

    @GetMapping("/verification-status")
    @Operation(summary = "Get Verification Status", description = "Retrieves verification status and preference details for the specified email")
    public ResponseEntity<ApiResponse<VerificationStatusResponse>> getVerificationStatus(@RequestParam String email) {
        return ResponseEntity.ok(ApiResponse.success(authService.getVerificationStatus(email), "Verification status retrieved."));
    }

    @PutMapping("/verification-method")
    @Operation(summary = "Change Verification Method", description = "Allows the user to switch preferred verification method before account is verified")
    public ResponseEntity<ApiResponse<Void>> updateVerificationMethod(@Valid @RequestBody UpdateVerificationMethodRequest request) {
        authService.updateVerificationMethod(request);
        return ResponseEntity.ok(ApiResponse.emptySuccess("Verification method updated successfully. A new code has been dispatched."));
    }
}
