package com.mediaforge.backend.config.logging;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * Logs method, URI, response status, and duration for every HTTP request.
 *
 * Registered automatically as a servlet Filter bean by Spring Boot
 * (no explicit FilterRegistrationBean needed for a single filter).
 *
 * Ordered to run as early as possible in the filter chain (HIGHEST_PRECEDENCE)
 * so timing captures the full request lifecycle, including any filters
 * added by future phases (e.g. JWT auth filter).
 *
 * Request/response bodies are intentionally NOT logged here to avoid
 * leaking sensitive data (credentials, tokens, PII) into logs — only
 * routing metadata is captured. This can be extended later with
 * profile-gated body logging if a specific debugging need arises.
 */
@Slf4j
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class RequestLoggingFilter extends OncePerRequestFilter {

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        long startTime = System.currentTimeMillis();
        String method = request.getMethod();
        String uri = request.getRequestURI();
        String queryString = request.getQueryString();
        String fullPath = queryString != null ? uri + "?" + queryString : uri;

        try {
            filterChain.doFilter(request, response);
        } finally {
            long duration = System.currentTimeMillis() - startTime;
            int status = response.getStatus();

            if (status >= 500) {
                log.error("{} {} -> {} ({} ms)", method, fullPath, status, duration);
            } else if (status >= 400) {
                log.warn("{} {} -> {} ({} ms)", method, fullPath, status, duration);
            } else {
                log.info("{} {} -> {} ({} ms)", method, fullPath, status, duration);
            }
        }
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getRequestURI();
        // Skip noisy/high-frequency infrastructure endpoints
        return path.startsWith("/actuator/health");
    }
}