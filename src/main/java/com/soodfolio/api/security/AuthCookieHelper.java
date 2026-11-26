package com.soodfolio.api.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Component;

import java.time.Duration;

@Component
public class AuthCookieHelper {

    public static final String REFRESH_TOKEN_COOKIE_NAME = "soodfolio_refresh_token";
    public static final String OAUTH_STATE_COOKIE_NAME = "soodfolio_oauth_state";
    public static final String AUTH_COOKIE_PATH = "/api/v1/auth";

    @Value("${app.cookie.secure:false}")
    private boolean cookieSecure;

    @Value("${app.cookie.same-site:Lax}")
    private String cookieSameSite;

    @Value("${app.cookie.domain:}")
    private String cookieDomain;

    public ResponseCookie createRefreshTokenCookie(String refreshToken) {
        return buildCookie(REFRESH_TOKEN_COOKIE_NAME, refreshToken != null ? refreshToken : "", Duration.ofDays(7));
    }

    public ResponseCookie createClearRefreshTokenCookie() {
        return buildCookie(REFRESH_TOKEN_COOKIE_NAME, "", Duration.ZERO);
    }

    public ResponseCookie createOAuthStateCookie(String state) {
        return buildCookie(OAUTH_STATE_COOKIE_NAME, state != null ? state : "", Duration.ofSeconds(300));
    }

    public ResponseCookie createClearOAuthStateCookie() {
        return buildCookie(OAUTH_STATE_COOKIE_NAME, "", Duration.ZERO);
    }

    private ResponseCookie buildCookie(String name, String value, Duration maxAge) {
        String effectiveSameSite = (cookieSameSite != null && !cookieSameSite.isBlank())
                ? cookieSameSite.trim()
                : "Lax";
        boolean effectiveSecure = cookieSecure || "None".equalsIgnoreCase(effectiveSameSite);

        ResponseCookie.ResponseCookieBuilder builder = ResponseCookie.from(name, value)
                .httpOnly(true)
                .secure(effectiveSecure)
                .path(AUTH_COOKIE_PATH)
                .maxAge(maxAge)
                .sameSite(effectiveSameSite);

        if (cookieDomain != null && !cookieDomain.isBlank()) {
            builder.domain(cookieDomain.trim());
        }

        return builder.build();
    }
}
