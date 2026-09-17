package com.weatherrisk.controller;

import com.weatherrisk.dto.JwtResponseDTO;
import com.weatherrisk.dto.LoginRequestDTO;
import com.weatherrisk.dto.RegisterRequestDTO;
import com.weatherrisk.dto.UserInfoDTO;
import com.weatherrisk.entity.User;
import com.weatherrisk.entity.enums.Role;
import com.weatherrisk.repository.UserRepository;
import com.weatherrisk.security.JwtUtils;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@DisplayName("AuthController Integration Tests")
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtils jwtUtils;

    @AfterEach
    void tearDown() {
        userRepository.deleteAll();
    }

    @Test
    @DisplayName("POST /api/auth/register - successfully registers new user")
    void testRegisterSuccess() throws Exception {
        RegisterRequestDTO request = RegisterRequestDTO.builder()
                .username("newpilot")
                .password("password123")
                .confirmPassword("password123")
                .build();

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(content().string("User registered successfully!"));

        assertTrue(userRepository.existsByUsername("newpilot"));
        User user = userRepository.findByUsername("newpilot").orElseThrow();
        assertEquals(Role.USER, user.getRole());
        assertTrue(passwordEncoder.matches("password123", user.getPasswordHash()));
    }

    @Test
    @DisplayName("POST /api/auth/register - fails when username already exists")
    void testRegisterDuplicateUsername() throws Exception {
        User existing = User.builder()
                .username("existing")
                .passwordHash(passwordEncoder.encode("pass"))
                .role(Role.USER)
                .build();
        userRepository.save(existing);

        RegisterRequestDTO request = RegisterRequestDTO.builder()
                .username("existing")
                .password("password123")
                .confirmPassword("password123")
                .build();

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Username 'existing' is already taken"));
    }

    @Test
    @DisplayName("POST /api/auth/register - fails when passwords don't match")
    void testRegisterPasswordMismatch() throws Exception {
        RegisterRequestDTO request = RegisterRequestDTO.builder()
                .username("newpilot")
                .password("password123")
                .confirmPassword("different")
                .build();

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Passwords do not match"));
    }

    @Test
    @DisplayName("POST /api/auth/login - successfully authenticates and returns JWT")
    void testLoginSuccess() throws Exception {
        User user = User.builder()
                .username("testpilot")
                .passwordHash(passwordEncoder.encode("password123"))
                .role(Role.USER)
                .build();
        userRepository.save(user);

        LoginRequestDTO request = LoginRequestDTO.builder()
                .username("testpilot")
                .password("password123")
                .build();

        MvcResult result = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").exists())
                .andExpect(jsonPath("$.type").value("Bearer"))
                .andExpect(jsonPath("$.username").value("testpilot"))
                .andExpect(jsonPath("$.role").value("USER"))
                .andReturn();

        String responseBody = result.getResponse().getContentAsString();
        JwtResponseDTO response = objectMapper.readValue(responseBody, JwtResponseDTO.class);

        // Verify token is valid
        assertTrue(jwtUtils.validateJwtToken(response.getToken()));
        assertEquals("testpilot", jwtUtils.getUserNameFromJwtToken(response.getToken()));
        assertEquals("ROLE_USER", jwtUtils.getRoleFromJwtToken(response.getToken()));
    }

    @Test
    @DisplayName("POST /api/auth/login - fails with wrong password")
    void testLoginWrongPassword() throws Exception {
        User user = User.builder()
                .username("testpilot")
                .passwordHash(passwordEncoder.encode("password123"))
                .role(Role.USER)
                .build();
        userRepository.save(user);

        LoginRequestDTO request = LoginRequestDTO.builder()
                .username("testpilot")
                .password("wrongpassword")
                .build();

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value("UNAUTHORIZED"))
                .andExpect(jsonPath("$.message").value("Invalid username or password"));
    }

    @Test
    @DisplayName("POST /api/auth/login - fails for non-existent user")
    void testLoginNonExistentUser() throws Exception {
        LoginRequestDTO request = LoginRequestDTO.builder()
                .username("nonexistent")
                .password("password123")
                .build();

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("GET /api/auth/me - returns current user info with valid JWT")
    void testGetCurrentUser() throws Exception {
        User user = User.builder()
                .username("testpilot")
                .passwordHash(passwordEncoder.encode("password123"))
                .role(Role.USER)
                .build();
        userRepository.save(user);

        String token = jwtUtils.generateTokenFromUsername("testpilot", "ROLE_USER");

        mockMvc.perform(get("/api/auth/me")
                        .header("Authorization", "Bearer " + token)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("testpilot"))
                .andExpect(jsonPath("$.role").value("USER"))
                .andExpect(jsonPath("$.id").exists());
    }

    @Test
    @DisplayName("GET /api/auth/me - returns 401 without token")
    void testGetCurrentUserNoToken() throws Exception {
        mockMvc.perform(get("/api/auth/me")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("GET /api/auth/me - returns 401 with invalid token")
    void testGetCurrentUserInvalidToken() throws Exception {
        mockMvc.perform(get("/api/auth/me")
                        .header("Authorization", "Bearer invalid.token")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("Admin login returns ADMIN role")
    void testAdminLogin() throws Exception {
        User admin = User.builder()
                .username("admin")
                .passwordHash(passwordEncoder.encode("admin123"))
                .role(Role.ADMIN)
                .build();
        userRepository.save(admin);

        LoginRequestDTO request = LoginRequestDTO.builder()
                .username("admin")
                .password("admin123")
                .build();

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.role").value("ADMIN"));
    }
}