package com.mediaforge.backend.config.properties;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;
import org.springframework.validation.annotation.Validated;

/**
 * Type-safe JWT configuration bound from application*.properties under
 * the "jwt" prefix.
 *
 * Example application.properties:
 * jwt.secret=change-this-to-a-long-random-base64-or-plain-secret-in-each-environment
 * jwt.expiration=3600000
 * jwt.refresh-expiration=604800000
 *
 * Defaults below are development-only placeholders so the application
 * context still starts if these properties are not yet externalized —
 * they must be overridden with a real secret before any production use.
 */
@Getter
@Setter
@Validated
@Component
@ConfigurationProperties(prefix = "jwt")
public class JwtProperties {

    /**
     * Signing secret. For HS256/HS384/HS512, must be long enough for the
     * chosen algorithm (HS256 requires at least 256 bits / 32 bytes).
     */
    @NotBlank
    private String secret = "dev-only-placeholder-secret-please-override-me-1234567890";

    /** Access token validity, in milliseconds. Default: 1 hour. */
    @Positive
    private long expiration = 3_600_000L;

    /** Refresh token validity, in milliseconds. Default: 7 days. */
    @Positive
    private long refreshExpiration = 604_800_000L;
}