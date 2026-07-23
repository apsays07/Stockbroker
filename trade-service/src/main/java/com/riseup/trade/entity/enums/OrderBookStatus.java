package com.riseup.trade.entity.enums;

/**
 * Represents the lifecycle status of an order within the matching engine's order book.
 * OPEN -> EXECUTABLE -> PARTIALLY_FILLED -> FILLED or CANCELLED
 */
public enum OrderBookStatus {
    /** Order is in the book but waiting for asset reservation (funds or shares). */
    OPEN,
    /** Reservation confirmed. Order is eligible for price-time priority matching. */
    EXECUTABLE,
    /** Partially matched. Remaining quantity stays in the book. */
    PARTIALLY_FILLED,
    /** Fully matched and removed from the book. Terminal state. */
    FILLED,
    /** Cancelled before matching. Terminal state. */
    CANCELLED
}
