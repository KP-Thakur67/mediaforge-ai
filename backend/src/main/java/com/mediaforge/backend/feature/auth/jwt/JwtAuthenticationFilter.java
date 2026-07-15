package com.mediaforge.backend.feature.auth.jwt;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * Extracts and validates a JWT from the Authorization header, if present.
 *
 * Phase 3D scope only: this filter does NOT authenticate the request.
 * There is no SecurityConfig or SecurityContext population yet — that
 * requires UserDetailsService, which is introduced in Phase 3E. For now,
 * this filter only demonstrates/prepares token extraction and validation,
 * then always continues the filter chain regardless of outcome.
 *
 * Not yet registered into any Spring Security filter chain (none exists
 * yet). As a @Component implementing Filter, Spring Boot will still
 * auto-register it as a generic servlet filter running on every request,
 * consistent with RequestLoggingFilter from Phase 2, until SecurityConfig
 * takes over explicit filter chain ordering in a later phase.
 */
@Slf4j
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private static final String AUTHORIZATION_HEADER = "Authorization";
    private static final String BEARER_PREFIX = "Bearer ";

    private final JwtService jwtService;

    public JwtAuthenticationFilter(JwtService jwtService) {
        this.jwtService = jwtService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        String authHeader = request.getHeader(AUTHORIZATION_HEADER);

        if (authHeader == null || !authHeader.startsWith(BEARER_PREFIX)) {
            filterChain.doFilter(request, response);
            return;
        }

        String token = authHeader.substring(BEARER_PREFIX.length());

        try {
            if (jwtService.isTokenValid(token)) {
                String username = jwtService.extractUsername(token);
                log.debug("Valid JWT presented for subject '{}' on {} {}",
                        username, request.getMethod(), request.getRequestURI());

                // TODO (Phase 3E): load user via UserDetailsService using `username`,
                //  construct an Authentication object, and set it on
                //  SecurityContextHolder.getContext().setAuthentication(...)
                //  once SecurityConfig and UserDetailsService exist.
            } else {
                log.debug("Invalid or expired JWT presented on {} {}",
                        request.getMethod(), request.getRequestURI());
            }
        } catch (Exception ex) {
            log.warn("Error processing JWT on {} {}: {}",
                    request.getMethod(), request.getRequestURI(), ex.getMessage());
        }

        filterChain.doFilter(request, response);
    }
}