package com.riseup.backend.kafka.domain;

public enum OutboxStatus {
    PENDING,
    PUBLISHED,
    FAILED
}
