package com.riseup.backend.notifications.domain;

import com.riseup.backend.auth.domain.User;
import com.riseup.backend.core.domain.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "notification_preferences")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class NotificationPreference extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", updatable = false, nullable = false)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @Column(name = "email_enabled")
    private boolean emailEnabled;

    @Column(name = "order_notifications")
    private boolean orderNotifications;

    @Column(name = "wallet_notifications")
    private boolean walletNotifications;

    @Column(name = "portfolio_notifications")
    private boolean portfolioNotifications;

    @Column(name = "price_alert_notifications")
    private boolean priceAlertNotifications;

    @Column(name = "marketing_notifications")
    private boolean marketingNotifications;

    @Builder.Default
    @Column(name = "sms_enabled")
    private boolean smsEnabled = true;

    @Builder.Default
    @Column(name = "push_enabled")
    private boolean pushEnabled = true;
}
