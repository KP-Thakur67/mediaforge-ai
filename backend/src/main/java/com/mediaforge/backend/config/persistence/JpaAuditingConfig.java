package com.mediaforge.backend.config.persistence;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

/**
 * Enables automatic population of @CreatedDate / @LastModifiedDate
 * fields on entities extending BaseEntity.
 *
 * When JWT/Auth is built in a later phase, this can be extended with an
 * AuditorAware<String> bean (auditorAwareRef = "auditorProvider") to also
 * populate createdBy/updatedBy from the authenticated principal.
 * Not added now, since authentication does not exist yet.
 */
@Configuration
@EnableJpaAuditing
public class JpaAuditingConfig {
}