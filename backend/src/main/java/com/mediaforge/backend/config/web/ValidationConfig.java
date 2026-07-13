package com.mediaforge.backend.config.web;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.validation.beanvalidation.MethodValidationPostProcessor;

/**
 * Enables method-level validation (@Validated on service/controller classes,
 * validating individual @RequestParam / @PathVariable arguments, not just
 * @RequestBody objects).
 *
 * Bean Validation on @RequestBody DTOs works out of the box via
 * spring-boot-starter-validation and needs no extra config; this bean
 * only extends validation to method parameters.
 */
@Configuration
public class ValidationConfig {

    @Bean
    public MethodValidationPostProcessor methodValidationPostProcessor() {
        return new MethodValidationPostProcessor();
    }
}