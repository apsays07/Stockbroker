package com.riseup.auth.service.impl;

import com.riseup.auth.dto.request.*;
import com.riseup.auth.dto.response.*;
import com.riseup.auth.domain.*;
import com.riseup.auth.repository.*;
import com.riseup.auth.service.*;
import com.riseup.backend.auth.domain.VerificationMethod;
import com.riseup.backend.auth.util.UserAgentParser;
import com.riseup.backend.auth.dto.response.DeviceInfoResponse;
import com.riseup.backend.audit.annotation.Audit;
import com.riseup.backend.audit.domain.AuditActionType;
import com.riseup.backend.core.constants.enums.RoleType;
import com.riseup.backend.core.exception.InvalidCredentialsException;
import com.riseup.backend.core.exception.TokenExpiredException;
import com.riseup.backend.core.exception.TokenValidationException;
import com.riseup.backend.core.exception.EmailNotVerifiedException;
import com.riseup.backend.core.exception.MobileNotVerifiedException;
import com.riseup.auth.security.jwt.JwtTokenProvider;
import com.riseup.backend.kafka.event.*;
import io.micrometer.observation.annotation.Observed;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Transactional
@RequiredArgsConstructor
@Slf4j
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider tokenProvider;
    private final UserAgentParser userAgentParser;
    private final OtpService otpService;
    private final MobileOtpService mobileOtpService;
    private final EmailPublisher emailPublisher;
    private final SmsPublisher smsPublisher;
    private final OutboxService outboxService;

    @Value("${app.kafka.enabled:false}")
    private boolean kafkaEnabled;

    @Value("${jwt.refresh-token-expiration}")
    private long jwtRefreshExpirationMs;

    private String hashToken(String token) {
        if (token == null) {
            return null;
        }
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(token.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 algorithm not found", e);
        }
    }

    @Override
    @Observed(name = "auth.register")
    public UserResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.email())) {
            throw new IllegalArgumentException("Email is already in use");
        }
        if (userRepository.existsByPhone(request.phone())) {
            throw new IllegalArgumentException("Phone number is already in use");
        }

        VerificationMethod method = request.verificationMethod() != null ? request.verificationMethod() : VerificationMethod.EMAIL;

        User user = User.builder()
                .firstName(request.firstName())
                .lastName(request.lastName())
                .email(request.email())
                .phone(request.phone())
                .passwordHash(passwordEncoder.encode(request.password()))
                .enabled(false)
                .isActive(true)
                .status(UserStatus.ACTIVE)
                .roles(new HashSet<>())
                .preferredVerificationMethod(method)
                .build();

        Role userRole = roleRepository.findByName(RoleType.USER)
                .orElseThrow(() -> new IllegalArgumentException("Default User role not found"));
        user.getRoles().add(userRole);

        User savedUser = userRepository.save(user);

        String plainOtp;
        if (method == VerificationMethod.EMAIL) {
            EmailVerification ev = otpService.generateOtp(savedUser, OTPPurpose.EMAIL_VERIFICATION);
            plainOtp = ev.getPlainOtp();
            emailPublisher.publishVerificationEmail(savedUser, plainOtp);
        } else {
            MobileVerification mv = mobileOtpService.generateOtp(savedUser, OTPPurpose.MOBILE_VERIFICATION);
            plainOtp = mv.getPlainOtp();
            smsPublisher.sendSms(savedUser.getPhone(), "Your RiseUp verification OTP is: " + plainOtp);
        }

        Set<String> roles = savedUser.getRoles().stream()
                .map(r -> r.getName().name())
                .collect(Collectors.toSet());

        UserCreatedEvent createdEvent = UserCreatedEvent.builder()
                .eventId(UUID.randomUUID().toString())
                .eventType("user.created")
                .timestamp(Instant.now())
                .userId(savedUser.getId())
                .email(savedUser.getEmail())
                .roles(roles)
                .status(savedUser.getStatus().name())
                .enabled(savedUser.isEnabled())
                .verificationMethod(method.name())
                .emailVerified(false)
                .mobileVerified(false)
                .verificationDate(null)
                .failedOtpAttempts(0)
                .build();
        outboxService.createOutboxEvent(createdEvent);

        return new UserResponse(
                savedUser.getId(),
                savedUser.getEmail(),
                savedUser.getFirstName(),
                savedUser.getLastName(),
                savedUser.getPhone(),
                roles
        );
    }

    @Override
    @Audit(action = AuditActionType.LOGIN, entity = "USER", description = "User login")
    @Observed(name = "auth.login")
    public LoginResponse login(LoginRequest request, String ipAddress, String userAgent) {
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.email(), request.password())
            );
            SecurityContextHolder.getContext().setAuthentication(authentication);
        } catch (org.springframework.security.core.AuthenticationException e) {
            throw new InvalidCredentialsException("Invalid email or password");
        }

        User user = userRepository.findByEmailAndDeletedFalse(request.email())
                .orElseThrow(() -> new InvalidCredentialsException("Invalid email or password"));

        if (user.getPreferredVerificationMethod() == VerificationMethod.EMAIL && user.getEmailVerifiedAt() == null) {
            throw new EmailNotVerifiedException("Please verify your email before logging in.");
        }
        if (user.getPreferredVerificationMethod() == VerificationMethod.MOBILE && user.getMobileVerifiedAt() == null) {
            throw new MobileNotVerifiedException("Please verify your mobile number before logging in.");
        }

        String accessToken = tokenProvider.generateAccessToken(user.getEmail());
        String refreshTokenString = tokenProvider.generateRefreshToken(user.getEmail());
        String tokenHash = hashToken(refreshTokenString);
        String tokenFamily = UUID.randomUUID().toString();

        DeviceInfoResponse deviceInfo = userAgentParser.parse(userAgent);

        RefreshToken refreshToken = RefreshToken.builder()
                .user(user)
                .tokenHash(tokenHash)
                .expiryDate(Instant.now().plusMillis(jwtRefreshExpirationMs))
                .revoked(false)
                .deviceName(deviceInfo.deviceName())
                .browser(deviceInfo.browser())
                .operatingSystem(deviceInfo.operatingSystem())
                .ipAddress(ipAddress)
                .userAgent(userAgent)
                .lastUsedAt(Instant.now())
                .tokenFamily(tokenFamily)
                .build();
        refreshTokenRepository.save(refreshToken);

        Set<String> roles = user.getRoles().stream()
                .map(r -> r.getName().name())
                .collect(Collectors.toSet());

        UserResponse userResponse = new UserResponse(
                user.getId(),
                user.getEmail(),
                user.getFirstName(),
                user.getLastName(),
                user.getPhone(),
                roles
        );

        UserLoggedInEvent loggedInEvent = UserLoggedInEvent.builder()
                .eventId(UUID.randomUUID().toString())
                .eventType("user.logged_in")
                .timestamp(Instant.now())
                .userId(user.getId())
                .email(user.getEmail())
                .ipAddress(ipAddress)
                .device(deviceInfo.deviceName())
                .build();
        outboxService.createOutboxEvent(loggedInEvent);

        return new LoginResponse(userResponse, accessToken, refreshTokenString);
    }

    @Override
    @Audit(action = AuditActionType.TOKEN_REFRESH, entity = "USER", description = "Token refreshed")
    public RefreshResult refresh(String refreshToken, String ipAddress, String userAgent) {
        if (refreshToken == null || refreshToken.isBlank()) {
            throw new TokenValidationException("Refresh token is missing");
        }

        tokenProvider.validateToken(refreshToken);

        String tokenHash = hashToken(refreshToken);
        Optional<RefreshToken> tokenEntityOpt = refreshTokenRepository.findByTokenHash(tokenHash);

        if (tokenEntityOpt.isEmpty()) {
            throw new TokenValidationException("Invalid or revoked refresh token");
        }

        RefreshToken tokenEntity = tokenEntityOpt.get();

        if (tokenEntity.isRevoked()) {
            List<RefreshToken> family = refreshTokenRepository.findByTokenFamily(tokenEntity.getTokenFamily());
            Instant now = Instant.now();
            for (RefreshToken token : family) {
                if (!token.isRevoked()) {
                    token.setRevoked(true);
                    token.setRevokedAt(now);
                }
            }
            refreshTokenRepository.saveAll(family);

            throw new TokenValidationException("Potential replay attack detected. Session revoked.");
        }

        if (tokenEntity.getExpiryDate().isBefore(Instant.now())) {
            throw new TokenExpiredException("Refresh token is expired");
        }

        Instant now = Instant.now();
        tokenEntity.setRevoked(true);
        tokenEntity.setRevokedAt(now);

        User user = tokenEntity.getUser();
        String newAccessToken = tokenProvider.generateAccessToken(user.getEmail());
        String newRefreshTokenString = tokenProvider.generateRefreshToken(user.getEmail());
        String newRefreshTokenHash = hashToken(newRefreshTokenString);

        DeviceInfoResponse deviceInfo = userAgentParser.parse(userAgent);

        RefreshToken newRefreshToken = RefreshToken.builder()
                .user(user)
                .tokenHash(newRefreshTokenHash)
                .expiryDate(Instant.now().plusMillis(jwtRefreshExpirationMs))
                .revoked(false)
                .deviceName(deviceInfo.deviceName())
                .browser(deviceInfo.browser())
                .operatingSystem(deviceInfo.operatingSystem())
                .ipAddress(ipAddress)
                .userAgent(userAgent)
                .lastUsedAt(now)
                .tokenFamily(tokenEntity.getTokenFamily())
                .parentToken(tokenEntity)
                .build();
        newRefreshToken = refreshTokenRepository.save(newRefreshToken);

        tokenEntity.setReplacementToken(newRefreshToken);
        refreshTokenRepository.save(tokenEntity);

        return new RefreshResult(newAccessToken, newRefreshTokenString);
    }

    @Override
    @Audit(action = AuditActionType.LOGOUT, entity = "USER", description = "User logout")
    public void logout(String refreshToken, UUID userId) {
        if (refreshToken != null && !refreshToken.isBlank()) {
            String tokenHash = hashToken(refreshToken);
            refreshTokenRepository.findByTokenHashAndRevokedFalse(tokenHash).ifPresent(tokenEntity -> {
                tokenEntity.setRevoked(true);
                tokenEntity.setRevokedAt(Instant.now());
                refreshTokenRepository.save(tokenEntity);
            });
        } else if (userId != null) {
            List<RefreshToken> activeTokens = refreshTokenRepository.findByUserIdAndRevokedFalse(userId);
            Instant now = Instant.now();
            for (RefreshToken token : activeTokens) {
                token.setRevoked(true);
                token.setRevokedAt(now);
            }
            refreshTokenRepository.saveAll(activeTokens);
        }
    }

    @Override
    @Audit(action = AuditActionType.LOGOUT_ALL, entity = "USER", description = "Logout from all devices")
    public LogoutAllResponse logoutAll(UUID userId, String ipAddress) {
        List<RefreshToken> activeTokens = refreshTokenRepository.findByUserIdAndRevokedFalse(userId);
        Instant now = Instant.now();
        for (RefreshToken token : activeTokens) {
            token.setRevoked(true);
            token.setRevokedAt(now);
        }
        refreshTokenRepository.saveAll(activeTokens);

        return new LogoutAllResponse("Successfully logged out from all devices", activeTokens.size());
    }

    @Override
    @Transactional(readOnly = true)
    public ActiveSessionResponse getActiveSessions(UUID userId, String currentTokenHash) {
        List<RefreshToken> activeTokens = refreshTokenRepository
                .findByUserIdAndRevokedFalseAndExpiryDateAfterOrderByLastUsedAtDesc(userId, Instant.now());

        List<SessionResponse> sessionResponses = activeTokens.stream()
                .map(token -> new SessionResponse(
                        token.getId(),
                        token.getDeviceName(),
                        token.getBrowser(),
                        token.getOperatingSystem(),
                        token.getIpAddress(),
                        token.getCreatedAt(),
                        token.getLastUsedAt(),
                        token.getExpiryDate(),
                        token.getTokenHash().equals(currentTokenHash)
                ))
                .collect(Collectors.toList());

        return new ActiveSessionResponse(sessionResponses);
    }

    @Override
    @Audit(action = AuditActionType.SESSION_REVOKED, entity = "SESSION", description = "Force revoked session")
    public void revokeSession(UUID userId, Long sessionId, String ipAddress) {
        RefreshToken token = refreshTokenRepository.findById(sessionId)
                .orElseThrow(() -> new IllegalArgumentException("Session not found"));

        if (!token.getUser().getId().equals(userId)) {
            throw new org.springframework.security.access.AccessDeniedException("You are not authorized to revoke this session");
        }

        if (!token.isRevoked()) {
            token.setRevoked(true);
            token.setRevokedAt(Instant.now());
            refreshTokenRepository.save(token);
        }
    }

    @Override
    public void cleanupExpiredTokens() {
        Instant now = Instant.now();
        Instant retentionCutoff = now.minus(30, java.time.temporal.ChronoUnit.DAYS);
        refreshTokenRepository.deleteExpiredAndOldRevokedTokens(now, retentionCutoff);
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponse getCurrentUser(UUID userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        Set<String> roles = user.getRoles().stream()
                .map(r -> r.getName().name())
                .collect(Collectors.toSet());

        return new UserResponse(
                user.getId(),
                user.getEmail(),
                user.getFirstName(),
                user.getLastName(),
                user.getPhone(),
                roles
        );
    }

    @Override
    @Audit(action = AuditActionType.VERIFY_EMAIL, entity = "USER", description = "Verify email registration")
    public void verifyEmail(VerifyOtpRequest request) {
        User user = userRepository.findByEmailAndDeletedFalse(request.email())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        otpService.verifyOtp(user, request.otp(), request.purpose());

        user.setEmailVerifiedAt(Instant.now());
        user.setEnabled(true);
        userRepository.save(user);

        UserVerifiedEvent verifiedEvent = UserVerifiedEvent.builder()
                .eventId(UUID.randomUUID().toString())
                .eventType("user.verified")
                .timestamp(Instant.now())
                .userId(user.getId())
                .email(user.getEmail())
                .method("EMAIL")
                .build();
        outboxService.createOutboxEvent(verifiedEvent);

        emailPublisher.publishWelcomeEmail(user);
    }

    @Override
    @Audit(action = AuditActionType.SEND_OTP, entity = "USER", description = "Password reset OTP requested")
    public void forgotPassword(ForgotPasswordRequest request) {
        User user = userRepository.findByEmailAndDeletedFalse(request.email())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        EmailVerification ev = otpService.generateOtp(user, OTPPurpose.PASSWORD_RESET);
        emailPublisher.publishPasswordResetEmail(user, ev.getPlainOtp());
    }

    @Override
    @Audit(action = AuditActionType.PASSWORD_RESET, entity = "USER", description = "Password recovery reset successfully")
    public void resetPassword(ResetPasswordRequest request) {
        User user = userRepository.findByEmailAndDeletedFalse(request.email())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        otpService.verifyOtp(user, request.otp(), OTPPurpose.PASSWORD_RESET);

        user.setPasswordHash(passwordEncoder.encode(request.newPassword()));
        userRepository.save(user);

        PasswordResetEvent resetEvent = PasswordResetEvent.builder()
                .eventId(UUID.randomUUID().toString())
                .eventType("user.password_reset")
                .timestamp(Instant.now())
                .userId(user.getId())
                .email(user.getEmail())
                .build();
        outboxService.createOutboxEvent(resetEvent);

        emailPublisher.publishPasswordResetSuccessEmail(user);
    }

    @Override
    @Audit(action = AuditActionType.RESEND_OTP, entity = "USER", description = "Resend validation OTP code")
    public void resendOtp(ResendOtpRequest request) {
        User user = userRepository.findByEmailAndDeletedFalse(request.email())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        EmailVerification ev = otpService.generateOtp(user, request.purpose());

        if (request.purpose() == OTPPurpose.EMAIL_VERIFICATION) {
            emailPublisher.publishVerificationEmail(user, ev.getPlainOtp());
        } else if (request.purpose() == OTPPurpose.PASSWORD_RESET) {
            emailPublisher.publishPasswordResetEmail(user, ev.getPlainOtp());
        }
    }

    @Override
    @Audit(action = AuditActionType.MOBILE_OTP_VERIFIED, entity = "USER", description = "Verify mobile registration OTP")
    public void verifyMobileOtp(VerifyMobileOtpRequest request) {
        User user = userRepository.findByPhone(request.phoneNumber())
                .orElseThrow(() -> new IllegalArgumentException("User with phone number " + request.phoneNumber() + " not found"));

        mobileOtpService.verifyOtp(user, request.otp(), request.purpose());

        user.setMobileVerified(true);
        user.setMobileVerifiedAt(Instant.now());
        user.setEnabled(true);
        userRepository.save(user);

        UserVerifiedEvent verifiedEvent = UserVerifiedEvent.builder()
                .eventId(UUID.randomUUID().toString())
                .eventType("user.verified")
                .timestamp(Instant.now())
                .userId(user.getId())
                .email(user.getEmail())
                .method("MOBILE")
                .build();
        outboxService.createOutboxEvent(verifiedEvent);

        emailPublisher.publishWelcomeEmail(user);
    }

    @Override
    @Audit(action = AuditActionType.MOBILE_OTP_SENT, entity = "USER", description = "Send mobile OTP")
    public void sendMobileOtp(SendMobileOtpRequest request) {
        User user = userRepository.findByPhone(request.phoneNumber())
                .orElseThrow(() -> new IllegalArgumentException("User with phone number " + request.phoneNumber() + " not found"));

        MobileVerification mv = mobileOtpService.generateOtp(user, OTPPurpose.MOBILE_VERIFICATION);
        smsPublisher.sendSms(user.getPhone(), "Your RiseUp verification OTP is: " + mv.getPlainOtp());
    }

    @Override
    @Audit(action = AuditActionType.MOBILE_OTP_RESENT, entity = "USER", description = "Resend mobile OTP code")
    public void resendMobileOtp(ResendMobileOtpRequest request) {
        User user = userRepository.findByPhone(request.phoneNumber())
                .orElseThrow(() -> new IllegalArgumentException("User with phone number " + request.phoneNumber() + " not found"));

        MobileVerification mv = mobileOtpService.resendOtp(user, request.purpose());
        smsPublisher.sendSms(user.getPhone(), "Your RiseUp verification OTP is: " + mv.getPlainOtp());
    }

    @Override
    @Transactional(readOnly = true)
    public VerificationStatusResponse getVerificationStatus(String email) {
        User user = userRepository.findByEmailAndDeletedFalse(email)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        return new VerificationStatusResponse(
                user.getEmailVerifiedAt() != null,
                user.isMobileVerified(),
                user.getPreferredVerificationMethod().name()
        );
    }

    @Override
    @Audit(action = AuditActionType.VERIFICATION_METHOD_SELECTED, entity = "USER", description = "Change preferred verification method")
    public void updateVerificationMethod(UpdateVerificationMethodRequest request) {
        User user = userRepository.findByEmailAndDeletedFalse(request.email())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        if (user.getEmailVerifiedAt() != null || user.isMobileVerified()) {
            throw new IllegalArgumentException("Cannot change verification method once verified");
        }

        user.setPreferredVerificationMethod(request.verificationMethod());
        userRepository.save(user);

        String plainOtp;
        if (request.verificationMethod() == VerificationMethod.EMAIL) {
            EmailVerification ev = otpService.generateOtp(user, OTPPurpose.EMAIL_VERIFICATION);
            plainOtp = ev.getPlainOtp();
            emailPublisher.publishVerificationEmail(user, plainOtp);
        } else {
            MobileVerification mv = mobileOtpService.generateOtp(user, OTPPurpose.MOBILE_VERIFICATION);
            plainOtp = mv.getPlainOtp();
            smsPublisher.sendSms(user.getPhone(), "Your RiseUp verification OTP is: " + plainOtp);
        }
    }
}
