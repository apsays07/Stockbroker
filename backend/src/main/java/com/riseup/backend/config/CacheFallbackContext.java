package com.riseup.backend.config;

public class CacheFallbackContext {
    private static final ThreadLocal<Boolean> fallback = ThreadLocal.withInitial(() -> false);

    public static boolean isFallback() {
        return fallback.get();
    }

    public static void setFallback(boolean val) {
        fallback.set(val);
    }

    public static void clear() {
        fallback.remove();
    }
}
