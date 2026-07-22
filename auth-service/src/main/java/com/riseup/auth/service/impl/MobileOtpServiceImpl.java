package com.riseup.auth.service.impl;

import com.riseup.auth.config.OtpProperties;
import com.riseup.auth.domain.MobileVerification;
import com.riseup.auth.domain.OTPPurpose;
import com.riseup.auth.domain.User;
import com.riseup.auth.repository.MobileVerificationRepository;
import com.riseup.auth.repository.UserRepository;
import com.riseup.auth.service.MobileOtpService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class MobileOtpServiceImpl implements MobileOtpService {

    private final MobileVerificationRepository verificationRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final OtpProperties otpProperties;
    private final SecureRandom secureRandom = new SecureRandom();

    public MobileOtpServiceImpl(
            MobileVerificationRepository verificationRepository,
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            OtpProperties otpProperties) {
        this.verificationRepository = verificationRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.otpProperties = otpProperties;
    }

    private String generateSecureOtp() {
        int code = 100000 + secureRandom.nextInt(900000);
        return String.valueOf(code);
    }

    @Override
    public MobileVerification generateOtp(User user, OTPPurpose purpose) {
        if (user.getPhone() == null || user.getPhone().trim().isEmpty()) {
            throw new IllegalArgumentException("User does not have a registered phone number");
        }

        if (user.getLastOtpSentAt() != null) {
            Instant limitTime = user.getLastOtpSentAt().plus(Duration.ofSeconds(otpProperties.getMobileResendLimitSeconds()));
            if (Instant.now().isBefore(limitTime)) {
                long waitTime = Duration.between(Instant.now(), limitTime).toSeconds();
                throw new IllegalArgumentException("Please wait " + waitTime + " seconds before requesting another code");
            }
        }

        invalidatePreviousOtps(user, purpose);

        String plainOtp = generateSecureOtp();
        String hashedOtp = passwordEncoder.encode(plainOtp);

        MobileVerification verification = MobileVerification.builder()
                .user(user)
                .phoneNumber(user.getPhone())
                .otpHash(hashedOtp)
                .purpose(purpose)
                .expiresAt(Instant.now().plus(Duration.ofMinutes(otpProperties.getMobileExpiryMinutes())))
                .verified(false)
                .attempts(0)
                .build();
        verification.setPlainOtp(plainOtp);

        MobileVerification saved = verificationRepository.save(verification);

        user.setLastOtpSentAt(Instant.now());
        userRepository.save(user);

        return saved;
    }

    @Override
    public void verifyOtp(User user, String plainOtp, OTPPurpose purpose) {
        Optional<MobileVerification> verificationOpt = verificationRepository
                .findFirstByUserIdAndPurposeAndVerifiedFalseOrderByCreatedAtDesc(user.getId(), purpose);

        if (verificationOpt.isEmpty()) {
            throw new IllegalArgumentException("No active verification code found");
        }

        MobileVerification verification = verificationOpt.get();

        if (verification.getExpiresAt().isBefore(Instant.now())) {
            throw new IllegalArgumentException("Verification code has expired");
        }

        if (verification.getAttempts() >= otpProperties.getMobileMaxAttempts()) {
            throw new IllegalArgumentException("Maximum verification attempts exceeded. Please request a new code.");
        }

        if (!passwordEncoder.matches(plainOtp, verification.getOtpHash())) {
            verification.setAttempts(verification.getAttempts() + 1);
            verificationRepository.save(verification);
            throw new IllegalArgumentException("Invalid verification code");
        }

        verification.setVerified(true);
        verification.setVerifiedAt(Instant.now());
        verificationRepository.save(verification);
    }

    @Override
    public MobileVerification resendOtp(User user, OTPPurpose purpose) {
        long sentInLastHour = verificationRepository.countByPhoneNumberAndCreatedAtAfter(
                user.getPhone(), Instant.now().minus(Duration.ofHours(1))
        );
        if (sentInLastHour >= otpProperties.getMobileMaxResendsPerHour()) {
            throw new IllegalArgumentException("Maximum of " + otpProperties.getMobileMaxResendsPerHour() + " OTP resend requests per hour exceeded.");
        }
        return generateOtp(user, purpose);
    }

    private void invalidatePreviousOtps(User user, OTPPurpose purpose) {
        List<MobileVerification> pending = verificationRepository.findByUserIdAndPurposeAndVerifiedFalse(user.getId(), purpose);
        if (!pending.isEmpty()) {
            verificationRepository.deleteAll(pending);
        }
    }
}
