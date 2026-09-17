package com.weatherrisk.security;

import io.jsonwebtoken.*;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Date;

/**
 * JWT utility component for generating, parsing, and validating JSON Web Tokens.
 *
 * =========================================================================
 * ARCHITECTURAL CONTEXT (Stateless JWT Authentication):
 * =========================================================================
 * In a traditional stateful session architecture, the server stores session IDs in memory
 * or a database and sets a JSESSIONID cookie. In our modern React + REST API architecture,
 * we use stateless JWT authentication:
 *
 * 1. Token Structure:
 *    - Header: Algorithm & Token Type (HS256, JWT)
 *    - Payload / Claims: subject (username), role (USER / ADMIN), issuedAt (iat), expiration (exp)
 *    - Signature: HMAC-SHA256(Base64(Header) + "." + Base64(Payload), SecretKey)
 *
 * 2. Benefits:
 *    - Zero server-side session memory overhead
 *    - Horizontally scalable across multiple server instances
 *    - Perfectly decoupled for single-page application (React) consumption
 * =========================================================================
 */
@Component
@Slf4j
public class JwtUtils {

    @Value("${jwt.secret:404E635266556A586E3272357538782F413F4428472B4B6250645367566B5970}")
    private String jwtSecret;

    @Value("${jwt.expiration:86400000}")
    private long jwtExpirationMs;

    @Value("${jwt.token-prefix:Bearer}")
    private String tokenPrefix;

    @Value("${jwt.header-string:Authorization}")
    private String headerString;

    private SecretKey key;

    @PostConstruct
    public void init() {
        // Decode hex/base64 secret into HMAC-SHA key
        byte[] keyBytes = Decoders.BASE64.decode(jwtSecret);
        if (keyBytes.length < 32) {
            // If base64 decoding yields less than 256 bits, use raw UTF-8 bytes padded
            keyBytes = Decoders.BASE64URL.decode(jwtSecret);
        }
        this.key = Keys.hmacShaKeyFor(keyBytes);
    }

    /**
     * Generates a signed JWT token from an authenticated Spring Security Authentication object.
     */
    public String generateJwtToken(Authentication authentication) {
        UserDetails userPrincipal = (UserDetails) authentication.getPrincipal();
        String role = userPrincipal.getAuthorities().stream()
                .findFirst()
                .map(Object::toString)
                .orElse("ROLE_USER");

        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + jwtExpirationMs);

        return Jwts.builder()
                .subject(userPrincipal.getUsername())
                .claim("role", role)
                .issuedAt(now)
                .expiration(expiryDate)
                .signWith(key, Jwts.SIG.HS256)
                .compact();
    }

    /**
     * Generates a signed JWT token directly from username and role string (e.g. "ROLE_USER" or "ROLE_ADMIN").
     */
    public String generateTokenFromUsername(String username, String role) {
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + jwtExpirationMs);

        String normalizedRole = role.startsWith("ROLE_") ? role : "ROLE_" + role;

        return Jwts.builder()
                .subject(username)
                .claim("role", normalizedRole)
                .issuedAt(now)
                .expiration(expiryDate)
                .signWith(key, Jwts.SIG.HS256)
                .compact();
    }

    /**
     * Extracts username (Subject claim) from a signed JWT token.
     */
    public String getUserNameFromJwtToken(String token) {
        return Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload()
                .getSubject();
    }

    /**
     * Extracts role authority from a signed JWT token.
     */
    public String getRoleFromJwtToken(String token) {
        return Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload()
                .get("role", String.class);
    }

    /**
     * Validates JWT token signature, structure, and expiration.
     */
    public boolean validateJwtToken(String authToken) {
        if (authToken == null || authToken.trim().isEmpty()) {
            log.warn("JWT token is null or empty");
            return false;
        }

        try {
            Jwts.parser().verifyWith(key).build().parseSignedClaims(authToken);
            return true;
        } catch (SecurityException e) {
            log.error("Invalid JWT signature: {}", e.getMessage());
        } catch (MalformedJwtException e) {
            log.error("Invalid JWT token format: {}", e.getMessage());
        } catch (ExpiredJwtException e) {
            log.error("JWT token is expired: {}", e.getMessage());
        } catch (UnsupportedJwtException e) {
            log.error("JWT token is unsupported: {}", e.getMessage());
        } catch (IllegalArgumentException e) {
            log.error("JWT claims string is empty: {}", e.getMessage());
        }
        return false;
    }

    public String getTokenPrefix() {
        return tokenPrefix != null ? tokenPrefix : "Bearer";
    }

    public String getHeaderString() {
        return headerString != null ? headerString : "Authorization";
    }
}
