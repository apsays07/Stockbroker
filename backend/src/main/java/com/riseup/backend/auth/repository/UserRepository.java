package com.riseup.backend.auth.repository;

import com.riseup.backend.auth.domain.User;
import com.riseup.backend.auth.domain.UserStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface UserRepository extends JpaRepository<User, UUID>, JpaSpecificationExecutor<User> {

    Optional<User> findByEmail(String email);

    Optional<User> findByEmailAndDeletedFalse(String email);

    Optional<User> findByPhone(String phone);

    boolean existsByEmail(String email);

    boolean existsByPhone(String phone);

    List<User> findByDeletedFalse();

    long countByDeletedFalse();

    long countByStatusAndDeletedFalse(UserStatus status);

    long countByCreatedAtAfter(Instant time);
}
