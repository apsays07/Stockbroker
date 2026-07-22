package com.riseup.users.domain;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "user_settings", uniqueConstraints = {
    @UniqueConstraint(name = "unique_user_setting", columnNames = {"user_id", "setting_key"})
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserSetting extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "setting_key", nullable = false, length = 100)
    private String settingKey;

    @Column(name = "setting_value", length = 500)
    private String settingValue;
}
