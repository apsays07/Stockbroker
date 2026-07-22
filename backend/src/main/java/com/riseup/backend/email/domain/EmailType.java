package com.riseup.backend.email.domain;

public enum EmailType {
    WELCOME("Welcome"),
    VERIFY_EMAIL("Email Verification"),
    PASSWORD_RESET("Password Reset OTP"),
    PASSWORD_RESET_SUCCESS("Password Reset Successful"),
    ORDER_CONFIRMATION("Order Confirmation"),
    ORDER_CANCELLED("Order Cancelled"),
    WALLET_DEPOSIT("Wallet Deposit Receipt"),
    WALLET_WITHDRAW("Wallet Withdrawal Receipt"),
    PRICE_ALERT("Price Alert Triggered"),
    ACCOUNT_SUSPENDED("Account Suspended Alert");

    private final String displayName;

    EmailType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
