package com.mediaforge.backend.feature.auth.service;

import com.mediaforge.backend.feature.auth.dto.AuthResponse;
import com.mediaforge.backend.feature.auth.dto.LoginRequest;
import com.mediaforge.backend.feature.auth.dto.RegisterRequest;

/**
 * Authentication use cases.
 * Implementation (AuthServiceImpl) is a skeleton in Phase 3B —
 * password hashing, JWT issuance, and full authentication logic
 * are implemented in a later phase.
 */
public interface AuthService {

    AuthResponse register(RegisterRequest request);

    AuthResponse login(LoginRequest request);
}