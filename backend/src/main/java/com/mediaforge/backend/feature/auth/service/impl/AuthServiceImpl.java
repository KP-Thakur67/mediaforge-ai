package com.mediaforge.backend.feature.auth.service.impl;

import com.mediaforge.backend.common.exception.BadRequestException;
import com.mediaforge.backend.common.exception.DuplicateResourceException;
import com.mediaforge.backend.config.properties.JwtProperties;
import com.mediaforge.backend.feature.auth.dto.AuthResponse;
import com.mediaforge.backend.feature.auth.dto.LoginRequest;
import com.mediaforge.backend.feature.auth.dto.RegisterRequest;
import com.mediaforge.backend.feature.auth.entity.User;
import com.mediaforge.backend.feature.auth.enums.Role;
import com.mediaforge.backend.feature.auth.jwt.JwtService;
import com.mediaforge.backend.feature.auth.mapper.UserMapper;
import com.mediaforge.backend.feature.auth.repository.UserRepository;
import com.mediaforge.backend.feature.auth.security.CustomUserDetails;
import com.mediaforge.backend.feature.auth.service.AuthService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final JwtProperties jwtProperties;
    private final PasswordEncoder passwordEncoder;

    public AuthServiceImpl(UserRepository userRepository,
                           UserMapper userMapper,
                           AuthenticationManager authenticationManager,
                           JwtService jwtService,
                           JwtProperties jwtProperties,
                           PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.userMapper = userMapper;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.jwtProperties = jwtProperties;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException("User", "email", request.getEmail());
        }

        User user = userMapper.toEntity(request);

        // Hash password before saving
        user.setPassword(passwordEncoder.encode(request.getPassword()));

        user.setRole(Role.USER);
        user.setEnabled(true);
        user.setEmailVerified(false);

        userRepository.save(user);

        return buildAuthResponse(user);
    }

    @Override
    public AuthResponse login(LoginRequest request) {
        Authentication authentication;
        try {
            authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword()));
        } catch (BadCredentialsException ex) {
            throw new BadRequestException("Invalid email or password");
        }

        CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
        return buildAuthResponse(userDetails.getUser());
    }

    // Build access token response for a given user
    private AuthResponse buildAuthResponse(User user) {
        String accessToken = jwtService.generateAccessToken(
                user.getEmail(),
                Map.of("role", user.getRole().name()));

        return AuthResponse.builder()
                .accessToken(accessToken)
                .tokenType("Bearer")
                .expiresIn(jwtProperties.getExpiration())
                .build();
    }
}