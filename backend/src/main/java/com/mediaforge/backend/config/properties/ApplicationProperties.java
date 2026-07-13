package com.mediaforge.backend.config.properties;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;
import org.springframework.validation.annotation.Validated;

import java.util.ArrayList;
import java.util.List;

/**
 * Centralized, type-safe application configuration bound from
 * application*.yml under the "app" prefix.
 *
 * Registered as a bean via @Component + @ConfigurationProperties,
 * which Spring Boot auto-scans (no changes to BackendApplication.java required).
 *
 * Example application.yml:
 * app:
 *   name: MediaForge AI
 *   version: 0.0.1
 *   description: AI-powered media processing platform
 *   cors:
 *     allowed-origins:
 *       - http://localhost:3000
 *     allowed-methods:
 *       - GET
 *       - POST
 *       - PUT
 *       - DELETE
 *       - PATCH
 *       - OPTIONS
 *     allowed-headers:
 *       - "*"
 *     allow-credentials: true
 *     max-age: 3600
 */
@Getter
@Setter
@Validated
@Component
@ConfigurationProperties(prefix = "app")
public class ApplicationProperties {

    @NotBlank
    private String name = "MediaForge AI";

    private String version = "0.0.1";

    private String description = "AI-powered media processing platform";

    private final Cors cors = new Cors();

    @Getter
    @Setter
    public static class Cors {

        /**
         * Origins allowed to make cross-origin requests.
         * Must NOT contain "*" when allowCredentials is true (browser spec restriction).
         */
        private List<String> allowedOrigins = new ArrayList<>(List.of("http://localhost:3000"));

        private List<String> allowedMethods = new ArrayList<>(
                List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));

        private List<String> allowedHeaders = new ArrayList<>(List.of("*"));

        private List<String> exposedHeaders = new ArrayList<>(List.of("Authorization"));

        private boolean allowCredentials = true;

        /** How long (seconds) the browser may cache a preflight response. */
        private long maxAge = 3600L;
    }
}