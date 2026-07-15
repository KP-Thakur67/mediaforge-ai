package com.mediaforge.backend.feature.auth.jwt;

import com.mediaforge.backend.config.properties.JwtProperties;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

/**
 * JWT generation, parsing, and validation.
 *
 * This is infrastructure only — it does not authenticate anyone or
 * touch UserDetailsService (that is Phase 3E). It provides the building
 * blocks (generate/extract/validate) that AuthServiceImpl and
 * JwtAuthenticationFilter will be wired to use once Spring Security is
 * introduced.
 */
@Slf4j
@Service
public class JwtService {

    private final JwtProperties jwtProperties;
    private final SecretKey signingKey;

    public JwtService(JwtProperties jwtProperties) {
        this.jwtProperties = jwtProperties;
        this.signingKey = Keys.hmacShaKeyFor(
                jwtProperties.getSecret().getBytes(StandardCharsets.UTF_8));
    }

    /**
     * Generates an access token for the given subject (typically the user's email).
     */
    public String generateAccessToken(String subject) {
        return generateToken(subject, Map.of(), jwtProperties.getExpiration());
    }

    /**
     * Generates an access token for the given subject with extra claims
     * (e.g. role) embedded in the payload.
     */
    public String generateAccessToken(String subject, Map<String, Object> extraClaims) {
        return generateToken(subject, extraClaims, jwtProperties.getExpiration());
    }

    /**
     * Generates a refresh token for the given subject.
     */
    public String generateRefreshToken(String subject) {
        return generateToken(subject, Map.of(), jwtProperties.getRefreshExpiration());
    }

    private String generateToken(String subject, Map<String, Object> extraClaims, long validityMillis) {
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + validityMillis);

        return Jwts.builder()
                .claims(new HashMap<>(extraClaims))
                .subject(subject)
                .issuedAt(now)
                .expiration(expiryDate)
                .signWith(signingKey)
                .compact();
    }

    /**
     * Extracts the subject (username/email) from a token.
     * Does not verify expiry beyond what parsing itself enforces.
     */
    public String extractUsername(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    public Date extractExpiration(String token) {
        return extractClaim(token, Claims::getExpiration);
    }

    public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        Claims claims = extractAllClaims(token);
        return claimsResolver.apply(claims);
    }

    private Claims extractAllClaims(String token) {
        return Jwts.parser()
                .verifyWith(signingKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    /**
     * Validates that a token is well-formed, correctly signed, not expired,
     * and belongs to the given subject.
     *
     * Does NOT check user account status (enabled/emailVerified) — that
     * requires UserDetailsService and belongs to Phase 3E.
     */
    public boolean isTokenValid(String token, String expectedSubject) {
        try {
            String subject = extractUsername(token);
            return subject.equals(expectedSubject) && !isTokenExpired(token);
        } catch (JwtException | IllegalArgumentException ex) {
            log.warn("JWT validation failed: {}", ex.getMessage());
            return false;
        }
    }

    /**
     * Validates that a token is well-formed, correctly signed, and not expired,
     * without checking against a specific expected subject.
     */
    public boolean isTokenValid(String token) {
        try {
            extractAllClaims(token);
            return !isTokenExpired(token);
        } catch (JwtException | IllegalArgumentException ex) {
            log.warn("JWT validation failed: {}", ex.getMessage());
            return false;
        }
    }

    private boolean isTokenExpired(String token) {
        try {
            return extractExpiration(token).before(new Date());
        } catch (ExpiredJwtException ex) {
            return true;
        }
    }
}