package com.mediaforge.backend.config.openapi;

import com.mediaforge.backend.config.properties.ApplicationProperties;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Swagger / OpenAPI documentation configuration.
 *
 * Metadata (title, version, description) is sourced from ApplicationProperties
 * rather than hardcoded, so it stays in sync with app.name / app.version in
 * application*.properties.
 *
 * No security scheme is registered here — the Swagger UI "Authorize" button
 * is intentionally not shown, since authentication does not exist yet in
 * this project. A Bearer/JWT scheme will be added here once Phase 3B
 * (JWT/Auth) is implemented.
 */
@Configuration
public class OpenApiConfig {

    private final ApplicationProperties applicationProperties;

    public OpenApiConfig(ApplicationProperties applicationProperties) {
        this.applicationProperties = applicationProperties;
    }

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI().info(apiInfo());
    }

    private Info apiInfo() {
        return new Info()
                .title(applicationProperties.getName() + " API")
                .version(applicationProperties.getVersion())
                .description(applicationProperties.getDescription())
                .contact(new Contact()
                        .name("MediaForge AI Team"));
    }
}