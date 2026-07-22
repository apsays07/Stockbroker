package com.riseup.backend.email.repository;

import com.riseup.backend.email.domain.MobileVerification;
import com.riseup.backend.email.domain.OTPPurpose;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface MobileVerificationRepository extends JpaRepository<MobileVerification, Long> {

    Optional<MobileVerification> findFirstByUserIdAndPurposeAndVerifiedFalseOrderByCreatedAtDesc(UUID userId, OTPPurpose purpose);

    Optional<MobileVerification> findFirstByPhoneNumberAndPurposeAndVerifiedFalseOrderByCreatedAtDesc(String phoneNumber, OTPPurpose purpose);

    List<MobileVerification> findByUserIdAndPurposeAndVerifiedFalse(UUID userId, OTPPurpose purpose);

    List<MobileVerification> findByPhoneNumberAndPurposeAndVerifiedFalse(String phoneNumber, OTPPurpose purpose);

    @Modifying
    @Query("DELETE FROM MobileVerification mv WHERE mv.expiresAt < :now")
    void deleteExpiredBefore(@Param("now") Instant now);

    long countByPhoneNumberAndCreatedAtAfter(String phoneNumber, Instant since);

    @Query("SELECT COALESCE(SUM(mv.attempts), 0) FROM MobileVerification mv WHERE mv.user.id = :userId")
    int sumAttemptsByUserId(@Param("userId") UUID userId);
}
