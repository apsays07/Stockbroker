package com.riseup.backend.core.constants;

public final class ApiConstants {
    public static final String CORRELATION_ID_HEADER = "X-Correlation-ID";
    public static final String REQUEST_ID_HEADER = "X-Request-ID";
    public static final String USER_EMAIL_HEADER = "X-User-Email";
    public static final String USER_ROLES_HEADER = "X-User-Roles";
    public static final String ACCESS_TOKEN_COOKIE = "access_token";
    public static final String TRACE_ID_KEY = "traceId";
    public static final String SPAN_ID_KEY = "spanId";
    public static final String MDC_REQUEST_ID_KEY = "requestId";

    private ApiConstants() {}
}
