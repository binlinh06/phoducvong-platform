package com.phoducvong.common.security;

public final class SecurityHeaders {

    private SecurityHeaders() {
    }

    public static final String AUTHORIZATION = "Authorization";
    public static final String BEARER_PREFIX = "Bearer ";

    // Internal identity headers injected by API Gateway after JWT verification
    public static final String X_USER_ID = "X-User-Id";
    public static final String X_USERNAME = "X-Username";
    public static final String X_USER_ROLES = "X-User-Roles";
    public static final String X_STORE_ID = "X-Store-Id";

    // Guest QR session headers for DINE_IN_QR without login (SRS v1.3)
    public static final String X_GUEST_SESSION_ID = "X-Guest-Session-Id";
    public static final String X_GUEST_TABLE_ID = "X-Guest-Table-Id";

    // Cross-cutting reliability & tracing
    public static final String IDEMPOTENCY_KEY = "Idempotency-Key";
    public static final String X_TRACE_ID = "X-Trace-Id";
}
