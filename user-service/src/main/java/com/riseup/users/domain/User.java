package com.riseup.users.domain;

import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User extends BaseEntity {

    @Id
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    @Column(name = "email", nullable = false, unique = true, length = 255)
    private String email;

    @Builder.Default
    @Column(name = "enabled", nullable = false)
    private boolean enabled = true;

    @Builder.Default
    @Column(name = "deleted", nullable = false)
    private boolean deleted = false;

    @Column(name = "deleted_at")
    private Instant deletedAt;

    @Builder.Default
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private UserStatus status = UserStatus.ACTIVE;

    @Builder.Default
    @Column(name = "roles", columnDefinition = "text")
    @Convert(converter = SetStringConverter.class)
    private Set<String> roles = new HashSet<>();

    @Column(name = "verification_method", length = 50)
    private String verificationMethod;

    @Column(name = "email_verified")
    private boolean emailVerified;

    @Column(name = "mobile_verified")
    private boolean mobileVerified;

    @Column(name = "verification_date")
    private Instant verificationDate;

    @Column(name = "failed_otp_attempts")
    private int failedOtpAttempts;
}
