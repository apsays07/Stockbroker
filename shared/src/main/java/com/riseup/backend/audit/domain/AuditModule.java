package com.riseup.backend.audit.domain;

public enum AuditModule {
    AUTH("Authentication"),
    ORDERS("Orders"),
    WALLET("Wallet"),
    PORTFOLIO("Portfolio"),
    WATCHLIST("Watchlist"),
    ADMIN("Administration"),
    NOTIFICATION("Notifications"),
    SYSTEM("System");

    private final String displayName;

    AuditModule(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
