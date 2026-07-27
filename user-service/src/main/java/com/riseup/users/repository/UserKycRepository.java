package com.riseup.users.repository;

import com.riseup.users.domain.UserKyc;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface UserKycRepository extends JpaRepository<UserKyc, Long> {
    Optional<UserKyc> findByUserId(UUID userId);
}
