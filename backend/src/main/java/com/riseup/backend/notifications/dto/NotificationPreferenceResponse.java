package com.riseup.backend.notifications.dto;

public record NotificationPreferenceResponse(
    boolean emailEnabled,
    boolean orderNotifications,
    boolean walletNotifications,
    boolean portfolioNotifications,
    boolean priceAlertNotifications,
    boolean marketingNotifications
) {}
