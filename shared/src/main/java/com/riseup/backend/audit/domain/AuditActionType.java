package com.riseup.backend.audit.domain;

public enum AuditActionType {
    // Authentication
    LOGIN,
    LOGOUT,
    LOGOUT_ALL,
    TOKEN_REFRESH,
    PASSWORD_CHANGED,
    PASSWORD_RESET,
    VERIFY_EMAIL,
    SEND_OTP,
    RESEND_OTP,

    // Trading
    BUY_ORDER,
    SELL_ORDER,
    ORDER_PLACED,
    ORDER_CANCELLED,
    ORDER_MODIFIED,

    // Wallet
    WALLET_DEPOSIT,
    WALLET_WITHDRAW,

    // Portfolio
    PORTFOLIO_VIEWED,
    PORTFOLIO_UPDATED,

    // Watchlist
    WATCHLIST_ADD,
    WATCHLIST_REMOVE,

    // Notifications
    ALERT_CREATED,
    ALERT_DELETED,

    // Admin
    USER_SUSPENDED,
    USER_ACTIVATED,
    USER_ROLE_CHANGED,
    SESSION_REVOKED,
    ORDER_VIEWED,

    // System
    SETTINGS_UPDATED,
    EXPORT_GENERATED,

    // Mobile Verification
    MOBILE_OTP_SENT,
    MOBILE_OTP_VERIFIED,
    MOBILE_OTP_RESENT,
    MOBILE_OTP_FAILED,
    VERIFICATION_METHOD_SELECTED,

    // Caching & Rate Limiting
    CACHE_CLEARED,
    CACHE_EVICTED,
    RATE_LIMIT_EXCEEDED,
    SYSTEM
}
