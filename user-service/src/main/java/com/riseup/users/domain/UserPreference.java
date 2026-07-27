package com.riseup.users.domain;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "user_preferences")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserPreference extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @Builder.Default
    @Column(name = "email_enabled", nullable = false)
    private boolean emailEnabled = true;

    @Builder.Default
    @Column(name = "order_notifications", nullable = false)
    private boolean orderNotifications = true;

    @Builder.Default
    @Column(name = "wallet_notifications", nullable = false)
    private boolean walletNotifications = true;

    @Builder.Default
    @Column(name = "portfolio_notifications", nullable = false)
    private boolean portfolioNotifications = true;

    @Builder.Default
    @Column(name = "price_alert_notifications", nullable = false)
    private boolean priceAlertNotifications = true;

    @Builder.Default
    @Column(name = "marketing_notifications", nullable = false)
    private boolean marketingNotifications = true;
}
