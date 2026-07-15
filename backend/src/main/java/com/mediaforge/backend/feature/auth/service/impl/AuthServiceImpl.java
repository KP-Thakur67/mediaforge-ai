package com.mediaforge.backend.feature.auth.service.impl;

import com.mediaforge.backend.common.exception.BadRequestException;
import com.mediaforge.backend.common.exception.DuplicateResourceException;
import com.mediaforge.backend.common.exception.ResourceNotFoundException;
import com.mediaforge.backend.feature.auth.dto.AuthResponse;
import com.mediaforge.backend.feature.auth.dto.LoginRequest;
import com.mediaforge.backend.feature.auth.dto.RegisterRequest;
import com.mediaforge.backend.feature.auth.entity.User;
import com.mediaforge.backend.feature.auth.enums.Role;
import com.mediaforge.backend.feature.auth.mapper.UserMapper;
import com.mediaforge.backend.feature.auth.repository.UserRepository;
import com.mediaforge.backend.feature.auth.service.AuthService;
import org.springframework.stereotype.Service;

/**
 * Authentication service implementation — Phase 3C.
 *
 * INTENTIONALLY INSECURE (temporary): passwords are stored and compared
 * as plain text. This is a deliberate, time-boxed placeholder so the
 * register/login flow can be exercised end-to-end before Spring Security,
 * PasswordEncoder, and JWT are introduced in a later phase. Every plain-text
 * touchpoint below is marked with a TODO for that follow-up phase.
 *
 * accessToken/tokenType/expiresIn are returned as empty/zero placeholders
 * until JwtService exists — callers should not treat a non-throwing
 * register()/login() response as "authenticated" yet.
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

        // TODO: replace with PasswordEncoder.encode(request.getPassword()) in a later phase
        user.setPassword(request.getPassword());

        user.setRole(Role.USER);
        user.setEnabled(true);
        user.setEmailVerified(false);

        userRepository.save(user);

        // TODO: replace with a real token issued by JwtService in a later phase
        return AuthResponse.builder()
                .accessToken("")
                .tokenType("")
                .expiresIn(0)
                .build();
    }

    @Override
    public AuthResponse login(LoginRequest request) {
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new ResourceNotFoundException("User", "email", request.getEmail()));

        // TODO: replace with PasswordEncoder.matches(request.getPassword(), user.getPassword())
        //       once PasswordEncoder exists in a later phase.
        if (!user.getPassword().equals(request.getPassword())) {
            throw new BadRequestException("Invalid email or password");
        }

        // TODO: replace with a real token issued by JwtService in a later phase
        return AuthResponse.builder()
                .accessToken("")
                .tokenType("")
                .expiresIn(0)
                .build();
    }
}