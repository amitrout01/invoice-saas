package com.ambika.invoiceSaas.constant;

public final class SecurityConstant {

    private SecurityConstant() {

    }

    public static final String AUTHORIZATION = "Authorization";

    public static final String BEARER = "Bearer ";

    public static final String ROLE_ADMIN = "ROLE_ADMIN";

    public static final String ROLE_USER = "ROLE_USER";

    public static final String LOGIN_URL = "/api/auth/login";

    public static final String REGISTER_URL = "/api/auth/register";

    public static final String REFRESH_TOKEN_URL = "/api/auth/refresh-token";

    public static final String LOGOUT_URL = "/api/auth/logout";

}