package com.riseup.users.dto;

import jakarta.validation.constraints.NotNull;

public record NotificationPreferenceRequest(
    @NotNull(message = "emailEnabled cannot be null")
    Boolean emailEnabled,
    
    @NotNull(message = "orderNotifications cannot be null")
    Boolean orderNotifications,
    
    @NotNull(message = "walletNotifications cannot be null")
    Boolean walletNotifications,
    
    @NotNull(message = "portfolioNotifications cannot be null")
    Boolean portfolioNotifications,
    
    @NotNull(message = "priceAlertNotifications cannot be null")
    Boolean priceAlertNotifications,
    
    @NotNull(message = "marketingNotifications cannot be null")
    Boolean marketingNotifications
) {}
