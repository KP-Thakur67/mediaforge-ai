package com.mediaforge.backend.feature.auth.service.impl;

import com.mediaforge.backend.common.exception.DuplicateResourceException;
import com.mediaforge.backend.common.exception.ResourceNotFoundException;
import com.mediaforge.backend.feature.auth.dto.AuthResponse;
import com.mediaforge.backend.feature.auth.dto.LoginRequest;
import com.mediaforge.backend.feature.auth.dto.RegisterRequest;
import com.mediaforge.backend.feature.auth.entity.User;
import com.mediaforge.backend.feature.auth.mapper.UserMapper;
import com.mediaforge.backend.feature.auth.repository.UserRepository;
import com.mediaforge.backend.feature.auth.service.AuthService;
import org.springframework.stereotype.Service;

/**
 * Skeleton implementation of AuthService.
 *
 * This phase wires the structural flow only (lookup, duplicate checks,
 * entity mapping). Password hashing, JWT generation, and Spring
 * Security authentication are intentionally NOT implemented yet —
 * marked with TODOs — and will be added once PasswordEncoder,
 * JwtService, and AuthenticationManager exist in a later phase.
 */
@Service
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;

    public AuthServiceImpl(UserRepository userRepository, UserMapper userMapper) {
        this.userRepository = userRepository;
        this.userMapper = userMapper;
    }

    @Override
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException("User", "email", request.getEmail());
        }

        User user = userMapper.toEntity(request);

        // TODO: encode user.getPassword() using PasswordEncoder once it exists
        // TODO: set default role (e.g. Role.USER), enabled, and emailVerified flags
        // TODO: persist user via userRepository.save(user)
        // TODO: generate access token via JwtService once it exists
        // TODO: build and return a real AuthResponse with the issued token

        throw new UnsupportedOperationException(
                "AuthService.register is not yet implemented — password hashing and "
                        + "JWT issuance are pending a later phase");
    }

    @Override
    public AuthResponse login(LoginRequest request) {
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new ResourceNotFoundException("User", "email", request.getEmail()));

        // TODO: verify request.getPassword() against user.getPassword() using PasswordEncoder
        // TODO: authenticate via AuthenticationManager once SecurityConfig exists
        // TODO: generate access token via JwtService once it exists
        // TODO: build and return a real AuthResponse with the issued token

        throw new UnsupportedOperationException(
                "AuthService.login is not yet implemented — credential verification and "
                        + "JWT issuance are pending a later phase");
    }
}