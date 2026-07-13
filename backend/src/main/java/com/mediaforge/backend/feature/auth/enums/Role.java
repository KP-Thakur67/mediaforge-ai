package com.mediaforge.backend.feature.auth.enums;

/**
 * User authorization roles.
 * Referenced by User.role. No permission/authority logic implemented
 * here — that belongs to Phase 3B (JWT/SecurityConfig).
 */
public enum Role {
    USER,
    ADMIN
}