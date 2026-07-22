package com.riseup.backend.core.exception;

public class MobileNotVerifiedException extends RuntimeException {
    public MobileNotVerifiedException(String message) {
        super(message);
    }
}
