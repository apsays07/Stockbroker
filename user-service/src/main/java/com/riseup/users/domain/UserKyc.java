package com.riseup.users.domain;

import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;

@Entity
@Table(name = "user_kyc")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserKyc extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @Column(name = "document_id", nullable = false, length = 100)
    private String documentId;

    @Column(name = "provider_reference", length = 100)
    private String providerReference;

    @Builder.Default
    @Column(name = "verification_status", nullable = false, length = 50)
    private String verificationStatus = "PENDING";

    @Column(name = "verified_at")
    private Instant verifiedAt;
}
