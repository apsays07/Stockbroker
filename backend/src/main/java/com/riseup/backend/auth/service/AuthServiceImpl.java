package com.riseup.backend.auth.service;

import com.riseup.backend.auth.domain.RefreshToken;
import com.riseup.backend.auth.domain.Role;
import com.riseup.backend.auth.domain.User;
import com.riseup.backend.auth.dto.request.LoginRequest;
import com.riseup.backend.auth.dto.request.RegisterRequest;
import com.riseup.backend.auth.dto.response.LoginResult;
import com.riseup.backend.auth.dto.response.RefreshResult;
import com.riseup.backend.auth.dto.response.UserResponse;
import com.riseup.backend.auth.repository.RefreshTokenRepository;
import com.riseup.backend.auth.repository.RoleRepository;
import com.riseup.backend.auth.repository.UserRepository;
import com.riseup.backend.core.constants.enums.RoleType;
import com.riseup.backend.core.exception.InvalidCredentialsException;
import com.riseup.backend.core.exception.TokenExpiredException;
import com.riseup.backend.core.exception.TokenValidationException;
import com.riseup.backend.security.jwt.JwtTokenProvider;
import com.riseup.backend.wallet.domain.Wallet;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider tokenProvider;
    private final long jwtRefreshExpirationMs;

    public AuthServiceImpl(
            UserRepository userRepository,
            RoleRepository roleRepository,
            RefreshTokenRepository refreshTokenRepository,
            PasswordEncoder passwordEncoder,
            AuthenticationManager authenticationManager,
            JwtTokenProvider tokenProvider,
            @Value("${jwt.refresh-token-expiration}") long jwtRefreshExpirationMs) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.refreshTokenRepository = refreshTokenRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.tokenProvider = tokenProvider;
        this.jwtRefreshExpirationMs = jwtRefreshExpirationMs;
    }

    @Override
    public UserResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.email())) {
            throw new IllegalArgumentException("Email is already in use");
        }
        if (userRepository.existsByPhone(request.phone())) {
            throw new IllegalArgumentException("Phone number is already in use");
        }

        Role userRole = roleRepository.findByName(RoleType.USER)
                .orElseThrow(() -> new IllegalStateException("Default USER role not found"));

        User user = User.builder()
                .email(request.email())
                .passwordHash(passwordEncoder.encode(request.password()))
                .firstName(request.firstName())
                .lastName(request.lastName())
                .phone(request.phone())
                .enabled(true)
                .isActive(true)
                .roles(new HashSet<>(Collections.singletonList(userRole)))
                .build();

        Wallet wallet = Wallet.builder()
                .user(user)
                .availableBalance(BigDecimal.ZERO)
                .blockedBalance(BigDecimal.ZERO)
                .build();
        user.setWallet(wallet);

        User savedUser = userRepository.save(user);

        Set<String> roles = savedUser.getRoles().stream()
                .map(r -> r.getName().name())
                .collect(Collectors.toSet());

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
    public LoginResult login(LoginRequest request) {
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

        String accessToken = tokenProvider.generateAccessToken(user.getEmail());
        String refreshTokenString = tokenProvider.generateRefreshToken(user.getEmail());

        RefreshToken refreshToken = RefreshToken.builder()
                .user(user)
                .token(refreshTokenString)
                .expiryDate(Instant.now().plusMillis(jwtRefreshExpirationMs))
                .revoked(false)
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

        return new LoginResult(userResponse, accessToken, refreshTokenString);
    }

    @Override
    public RefreshResult refresh(String refreshToken) {
        if (refreshToken == null) {
            throw new TokenValidationException("Refresh token is missing");
        }
        
        tokenProvider.validateToken(refreshToken);

        RefreshToken tokenEntity = refreshTokenRepository.findByTokenAndRevokedFalse(refreshToken)
                .orElseThrow(() -> new TokenValidationException("Invalid or revoked refresh token"));

        if (tokenEntity.getExpiryDate().isBefore(Instant.now())) {
            throw new TokenExpiredException("Refresh token is expired");
        }

        tokenEntity.setRevoked(true);
        refreshTokenRepository.save(tokenEntity);

        User user = tokenEntity.getUser();
        String newAccessToken = tokenProvider.generateAccessToken(user.getEmail());
        String newRefreshTokenString = tokenProvider.generateRefreshToken(user.getEmail());

        RefreshToken newRefreshToken = RefreshToken.builder()
                .user(user)
                .token(newRefreshTokenString)
                .expiryDate(Instant.now().plusMillis(jwtRefreshExpirationMs))
                .revoked(false)
                .build();
        refreshTokenRepository.save(newRefreshToken);

        return new RefreshResult(newAccessToken, newRefreshTokenString);
    }

    @Override
    public void logout(String refreshToken, UUID userId) {
        if (refreshToken != null) {
            refreshTokenRepository.findByTokenAndRevokedFalse(refreshToken).ifPresent(tokenEntity -> {
                tokenEntity.setRevoked(true);
                refreshTokenRepository.save(tokenEntity);
            });
        }
        if (userId != null) {
            List<RefreshToken> activeTokens = refreshTokenRepository.findByUserIdAndRevokedFalse(userId);
            for (RefreshToken token : activeTokens) {
                token.setRevoked(true);
            }
            refreshTokenRepository.saveAll(activeTokens);
        }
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
}
