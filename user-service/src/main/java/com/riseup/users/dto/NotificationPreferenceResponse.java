package com.riseup.users.dto;

public record NotificationPreferenceResponse(
    boolean emailEnabled,
    boolean orderNotifications,
    boolean walletNotifications,
    boolean portfolioNotifications,
    boolean priceAlertNotifications,
    boolean marketingNotifications
) {}
