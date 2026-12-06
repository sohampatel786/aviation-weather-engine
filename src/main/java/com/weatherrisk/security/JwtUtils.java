package com.weatherrisk.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

/**
 * Utility for generating, signing, and validating JSON Web Tokens (JWT).
 * Uses HMAC-SHA256 with a 256-bit secret key.
 */
@Component
@Slf4j
public class JwtUtils {

    @Value("${jwt.secret}")
    private String jwtSecret;

    @Value("${jwt.expiration}")
    private long jwtExpirationMs;

    @Getter
    @Value("${jwt.token-prefix:Bearer}")
    private String tokenPrefix;

    @Getter
    @Value("${jwt.header-string:Authorization}")
    private String headerString;

    private SecretKey key;

    @PostConstruct
    public void init() {
        this.key = Keys.hmacShaKeyFor(jwtSecret.getBytes(StandardCharsets.UTF_8));
    }

    // Generate token from Authentication object after successful login
    public String generateJwtToken(Authentication authentication) {
        UserDetailsImpl userPrincipal = (UserDetailsImpl) authentication.getPrincipal();
        String role = userPrincipal.getAuthorities().stream()
                .findFirst()
                .map(GrantedAuthority::getAuthority)
                .orElse("ROLE_USER");

        return Jwts.builder()
                .subject(userPrincipal.getUsername())
                .claim("role", role)
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + jwtExpirationMs))
                .signWith(key)
                .compact();
    }

    // Generate token directly from UserDetails
    public String generateToken(UserDetails userDetails) {
        String role = userDetails.getAuthorities().stream()
                .findFirst()
                .map(GrantedAuthority::getAuthority)
                .orElse("ROLE_USER");

        return Jwts.builder()
                .subject(userDetails.getUsername())
                .claim("role", role)
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + jwtExpirationMs))
                .signWith(key)
                .compact();
    }

    // Generate token with username and role strings
    public String generateTokenFromUsername(String username, String role) {
        String roleClaim = role.startsWith("ROLE_") ? role : "ROLE_" + role;
        return Jwts.builder()
                .subject(username)
                .claim("role", roleClaim)
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + jwtExpirationMs))
                .signWith(key)
                .compact();
    }

    // Generate token with just username (defaults to ROLE_USER)
    public String generateTokenFromUsername(String username) {
        return generateTokenFromUsername(username, "USER");
    }

    // Extract username from token
    public String getUserNameFromJwtToken(String token) {
        return parseClaims(token).getSubject();
    }

    // Extract username (alias method)
    public String getUsernameFromToken(String token) {
        return getUserNameFromJwtToken(token);
    }

    // Extract role from token claims
    public String getRoleFromJwtToken(String token) {
        return (String) parseClaims(token).get("role");
    }

    // Validate token signature and expiration
    public boolean validateJwtToken(String token) {
        if (token == null || token.trim().isEmpty()) {
            return false;
        }
        try {
            parseClaims(token);
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            log.warn("Invalid JWT token: {}", e.getMessage());
            return false;
        }
    }

    // Validate token (alias method)
    public boolean validateToken(String token) {
        return validateJwtToken(token);
    }

    private Claims parseClaims(String token) {
        return Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}
