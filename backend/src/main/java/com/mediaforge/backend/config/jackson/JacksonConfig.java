package com.mediaforge.backend.config.jackson;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.springframework.boot.autoconfigure.jackson.Jackson2ObjectMapperBuilderCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.TimeZone;

/**
 * Jackson ObjectMapper configuration.
 *
 * Uses Jackson2ObjectMapperBuilderCustomizer rather than defining a
 * standalone ObjectMapper @Bean, so Spring Boot's own auto-configured
 * builder (which already wires in registered Jackson modules such as
 * jackson-datatype-jsr310 if present, Hibernate5/6 module, etc.) is
 * customized in place instead of being replaced outright. This avoids
 * accidentally losing auto-configuration that other starters depend on.
 */
@Configuration
public class JacksonConfig {

    @Bean
    public Jackson2ObjectMapperBuilderCustomizer jacksonCustomizer() {
        return builder -> builder
                .modules(new JavaTimeModule())
                .featuresToDisable(
                        SerializationFeature.WRITE_DATES_AS_TIMESTAMPS,
                        DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES
                )
                .featuresToEnable(
                        DeserializationFeature.READ_UNKNOWN_ENUM_VALUES_AS_NULL
                )
                .timeZone(TimeZone.getTimeZone("UTC"));
    }
}