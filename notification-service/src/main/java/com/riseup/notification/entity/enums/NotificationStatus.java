package com.riseup.notification.entity.enums;

public enum NotificationStatus {
    CREATED,
    QUEUED,
    DISPATCHING,
    DELIVERED,
    RETRYING,
    FAILED_TERMINAL,
    DISCARDED_PREFERENCE,
    SUPPRESSED_DEDUP,
    QUEUED_RATE_LIMIT
}
