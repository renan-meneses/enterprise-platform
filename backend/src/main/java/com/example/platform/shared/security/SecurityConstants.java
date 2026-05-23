package com.example.platform.shared.security;

public final class SecurityConstants {

    public static final String AUTHORIZATION_HEADER = "Authorization";
    public static final String BEARER_PREFIX = "Bearer ";
    public static final String TOKEN_TYPE = "Bearer";
    public static final String ROLES_CLAIM = "roles";
    public static final String PERMISSIONS_CLAIM = "permissions";
    public static final String MODULES_CLAIM = "modules";
    public static final String USER_ID_CLAIM = "userId";
    public static final String CORRELATION_ID_HEADER = "X-Correlation-Id";

    private SecurityConstants() {}
}
