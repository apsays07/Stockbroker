package com.riseup.users.domain;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "user_avatars")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserAvatar extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @Column(name = "storage_key", nullable = false)
    private String storageKey;

    @Column(name = "provider", nullable = false, length = 50)
    private String provider;

    @Column(name = "checksum")
    private String checksum;

    @Column(name = "content_type", length = 100)
    private String contentType;

    @Column(name = "file_size")
    private Long fileSize;
}
