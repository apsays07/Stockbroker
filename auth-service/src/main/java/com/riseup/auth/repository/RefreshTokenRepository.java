package com.riseup.auth.repository;

import com.riseup.auth.domain.RefreshToken;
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
public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {

    Optional<RefreshToken> findByTokenHash(String tokenHash);

    Optional<RefreshToken> findByTokenHashAndRevokedFalse(String tokenHash);

    List<RefreshToken> findByUserId(UUID userId);

    List<RefreshToken> findByUserIdAndRevokedFalse(UUID userId);

    List<RefreshToken> findByUserIdAndRevokedFalseAndExpiryDateAfterOrderByLastUsedAtDesc(UUID userId, Instant now);

    List<RefreshToken> findByTokenFamily(String tokenFamily);

    void deleteByUserId(UUID userId);

    long countByExpiryDateAfterAndRevokedFalse(Instant now);

    @Modifying
    @Query("DELETE FROM RefreshToken r WHERE r.expiryDate < :now OR (r.revoked = true AND r.revokedAt < :revokedCutoff)")
    void deleteExpiredAndOldRevokedTokens(@Param("now") Instant now, @Param("revokedCutoff") Instant revokedCutoff);
}
