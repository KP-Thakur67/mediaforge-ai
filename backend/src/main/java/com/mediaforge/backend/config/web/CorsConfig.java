package com.mediaforge.backend.config.web;

import com.mediaforge.backend.config.properties.ApplicationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

/**
 * CORS configuration for both frontend development and production.
 *
 * Exposes a CorsConfigurationSource bean rather than overriding
 * WebMvcConfigurer#addCorsMappings, so the same configuration can later
 * be reused by Spring Security's HttpSecurity#cors() once auth is added
 * — without duplicating origin/header/method lists in two places.
 *
 * Allowed origins, methods, headers, and credential/caching behavior are
 * all externalized via ApplicationProperties (app.cors.*), so dev and
 * prod profiles can define different origins without touching this class.
 */
@Configuration
public class CorsConfig {

    private final ApplicationProperties applicationProperties;

    public CorsConfig(ApplicationProperties applicationProperties) {
        this.applicationProperties = applicationProperties;
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        ApplicationProperties.Cors corsProps = applicationProperties.getCors();

        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(corsProps.getAllowedOrigins());
        configuration.setAllowedMethods(corsProps.getAllowedMethods());
        configuration.setAllowedHeaders(corsProps.getAllowedHeaders());
        configuration.setExposedHeaders(corsProps.getExposedHeaders());
        configuration.setAllowCredentials(corsProps.isAllowCredentials());
        configuration.setMaxAge(corsProps.getMaxAge());

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }
}