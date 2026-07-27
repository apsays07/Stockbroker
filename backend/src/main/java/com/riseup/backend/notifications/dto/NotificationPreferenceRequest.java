package com.riseup.backend.notifications.dto;

public record NotificationPreferenceRequest(
    Boolean emailEnabled,
    Boolean orderNotifications,
    Boolean walletNotifications,
    Boolean portfolioNotifications,
    Boolean priceAlertNotifications,
    Boolean marketingNotifications
) {}
