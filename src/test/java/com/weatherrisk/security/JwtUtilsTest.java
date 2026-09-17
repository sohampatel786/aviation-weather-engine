package com.weatherrisk.security;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("JwtUtils Unit Tests")
class JwtUtilsTest {

    private JwtUtils jwtUtils;

    @BeforeEach
    void setUp() {
        jwtUtils = new JwtUtils();
        // Set test secret (256-bit base64 key)
        ReflectionTestUtils.setField(jwtUtils, "jwtSecret", "404E635266556A586E3272357538782F413F4428472B4B6250645367566B5970");
        ReflectionTestUtils.setField(jwtUtils, "jwtExpirationMs", 86400000L);
        ReflectionTestUtils.setField(jwtUtils, "tokenPrefix", "Bearer");
        ReflectionTestUtils.setField(jwtUtils, "headerString", "Authorization");
        jwtUtils.init();
    }

    @Test
    @DisplayName("Generate token from Authentication object")
    void testGenerateJwtTokenFromAuthentication() {
        com.weatherrisk.entity.User user = com.weatherrisk.entity.User.builder()
                .id(1L)
                .username("testpilot")
                .passwordHash("hashedpass")
                .role(com.weatherrisk.entity.enums.Role.USER)
                .build();
        UserDetailsImpl userDetails = UserDetailsImpl.build(user);

        Authentication auth = new UsernamePasswordAuthenticationToken(
                userDetails,
                null,
                userDetails.getAuthorities()
        );

        String token = jwtUtils.generateJwtToken(auth);

        assertNotNull(token);
        assertTrue(token.length() > 20);
        assertTrue(jwtUtils.validateJwtToken(token));
        assertEquals("testpilot", jwtUtils.getUserNameFromJwtToken(token));
        assertEquals("ROLE_USER", jwtUtils.getRoleFromJwtToken(token));
    }

    @Test
    @DisplayName("Generate token from username and role string")
    void testGenerateTokenFromUsername() {
        String token = jwtUtils.generateTokenFromUsername("admin_user", "ADMIN");

        assertNotNull(token);
        assertTrue(jwtUtils.validateJwtToken(token));
        assertEquals("admin_user", jwtUtils.getUserNameFromJwtToken(token));
        assertEquals("ROLE_ADMIN", jwtUtils.getRoleFromJwtToken(token));
    }

    @Test
    @DisplayName("Validate invalid / malformed token returns false")
    void testValidateInvalidToken() {
        assertFalse(jwtUtils.validateJwtToken(null));
        assertFalse(jwtUtils.validateJwtToken(""));
        assertFalse(jwtUtils.validateJwtToken("not-a-valid-jwt-token"));
        assertFalse(jwtUtils.validateJwtToken("header.payload.invalidsignature"));
    }

    @Test
    @DisplayName("Token getters return correct defaults")
    void testTokenGetters() {
        assertEquals("Bearer", jwtUtils.getTokenPrefix());
        assertEquals("Authorization", jwtUtils.getHeaderString());
    }
}
