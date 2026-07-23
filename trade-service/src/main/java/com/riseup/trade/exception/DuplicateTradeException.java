package com.riseup.trade.exception;

public class DuplicateTradeException extends RuntimeException {
    public DuplicateTradeException(String message) {
        super(message);
    }
}
