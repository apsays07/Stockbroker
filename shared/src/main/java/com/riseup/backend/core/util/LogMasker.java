package com.riseup.backend.core.util;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class LogMasker {

    private static final Pattern JWT_PATTERN = Pattern.compile("(?i)(bearer\\s+)?eyJ[A-Za-z0-9-_=]+\\.[A-Za-z0-9-_=]+\\.?[A-Za-z0-9-_.+=]*");

    private static final String[] SENSITIVE_KEYS = {
        "password", "jwt", "refreshToken", "refresh_token", "authorization", 
        "otp", "pan", "bankAccount", "bank_account", "aadhaar", 
        "emailVerificationToken", "email_verification_token", 
        "resetPasswordToken", "reset_password_token", "verificationToken", "verification_token"
    };

    private static final Pattern[] KEY_PATTERNS;

    static {
        KEY_PATTERNS = new Pattern[SENSITIVE_KEYS.length];
        for (int i = 0; i < SENSITIVE_KEYS.length; i++) {
            // Regex to match sensitive key and its value in JSON or URL query format or raw string format
            // e.g. "password" : "val", password=val, password : val
            KEY_PATTERNS[i] = Pattern.compile("(?i)(\"" + SENSITIVE_KEYS[i] + "\"|" + SENSITIVE_KEYS[i] + ")(\\s*[:=]\\s*)(\"[^\"]*\"|[^&\\s\",}]+)");
        }
    }

    /**
     * Masks sensitive details in the input string.
     */
    public static String mask(String input) {
        if (input == null) {
            return null;
        }
        
        String result = input;
        
        // 1. Mask JWT tokens
        Matcher jwtMatcher = JWT_PATTERN.matcher(result);
        if (jwtMatcher.find()) {
            result = jwtMatcher.replaceAll("*****");
        }

        // 2. Mask sensitive keys
        for (Pattern keyPattern : KEY_PATTERNS) {
            Matcher keyMatcher = keyPattern.matcher(result);
            if (keyMatcher.find()) {
                result = keyMatcher.replaceAll("$1$2\"*****\"");
            }
        }

        return result;
    }

    /**
     * Safe wrapper to put masked values in MDC.
     */
    public static String maskMdcValue(String value) {
        if (value == null) {
            return null;
        }
        return mask(value);
    }

    /**
     * Recursively wraps a Throwable to mask sensitive data in messages and nested causes,
     * while preserving the original stack trace.
     */
    public static Throwable sanitizeThrowable(Throwable throwable) {
        if (throwable == null) {
            return null;
        }
        return new MaskedException(throwable);
    }

    private static class MaskedException extends RuntimeException {
        private final String maskedMessage;
        private final String className;

        public MaskedException(Throwable cause) {
            super(mask(cause.getMessage()), cause.getCause() != null ? new MaskedException(cause.getCause()) : null);
            this.maskedMessage = mask(cause.getMessage());
            this.className = cause.getClass().getName();
            this.setStackTrace(cause.getStackTrace());
        }

        @Override
        public String getMessage() {
            return this.maskedMessage;
        }

        @Override
        public String toString() {
            String message = getLocalizedMessage();
            return (message != null) ? (this.className + ": " + message) : this.className;
        }
    }
}
