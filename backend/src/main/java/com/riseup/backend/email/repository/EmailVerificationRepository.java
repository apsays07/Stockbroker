package com.riseup.backend.email.repository;

import com.riseup.backend.email.domain.EmailVerification;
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
public interface EmailVerificationRepository extends JpaRepository<EmailVerification, Long> {

    Optional<EmailVerification> findFirstByUserIdAndPurposeAndVerifiedFalseOrderByCreatedAtDesc(UUID userId, OTPPurpose purpose);

    List<EmailVerification> findByUserIdAndPurposeAndVerifiedFalse(UUID userId, OTPPurpose purpose);

    @Modifying
    @Query("DELETE FROM EmailVerification ev WHERE ev.expiresAt < :now")
    void deleteExpiredBefore(@Param("now") Instant now);

    @Query("SELECT COALESCE(SUM(ev.attempts), 0) FROM EmailVerification ev WHERE ev.user.id = :userId")
    int sumAttemptsByUserId(@Param("userId") UUID userId);
}
