package com.weatherrisk.security;

import com.weatherrisk.dto.AirportDTO;
import com.weatherrisk.entity.User;
import com.weatherrisk.entity.enums.Role;
import com.weatherrisk.repository.AircraftProfileRepository;
import com.weatherrisk.repository.AirportRepository;
import com.weatherrisk.repository.UserRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
@DisplayName("Security Integration Tests - RBAC & JWT")
class SecurityIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private AirportRepository airportRepository;

    @Autowired
    private AircraftProfileRepository aircraftProfileRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtils jwtUtils;

    private String userToken;
    private String adminToken;

    @BeforeEach
    void setUp() {
        userRepository.deleteAll();
        airportRepository.deleteAll();
        aircraftProfileRepository.deleteAll();

        // Seed test users
        User user = User.builder()
                .username("testuser")
                .passwordHash(passwordEncoder.encode("password123"))
                .role(Role.USER)
                .build();
        userRepository.save(user);

        User admin = User.builder()
                .username("testadmin")
                .passwordHash(passwordEncoder.encode("admin123"))
                .role(Role.ADMIN)
                .build();
        userRepository.save(admin);

        userToken = jwtUtils.generateTokenFromUsername("testuser", "ROLE_USER");
        adminToken = jwtUtils.generateTokenFromUsername("testadmin", "ROLE_ADMIN");
    }

    @AfterEach
    void tearDown() {
        userRepository.deleteAll();
        airportRepository.deleteAll();
        aircraftProfileRepository.deleteAll();
    }

    @Test
    @DisplayName("Public endpoints accessible without authentication")
    void testPublicEndpointsNoAuth() throws Exception {
        mockMvc.perform(get("/api/airports"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/aircraft"))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("Admin can create airport (POST /api/airports)")
    void testAdminCanCreateAirport() throws Exception {
        AirportDTO airport = AirportDTO.builder()
                .icaoCode("KTS1")
                .name("Test Airport 1")
                .elevationFt(100.0)
                .runwayHeading(90)
                .runwayLengthFt(5000.0)
                .build();

        mockMvc.perform(post("/api/airports")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(airport)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.icaoCode").value("KTS1"));
    }

    @Test
    @DisplayName("Regular user cannot create airport (403 Forbidden)")
    void testUserCannotCreateAirport() throws Exception {
        AirportDTO airport = AirportDTO.builder()
                .icaoCode("KTS2")
                .name("Test Airport 2")
                .elevationFt(100.0)
                .runwayHeading(90)
                .runwayLengthFt(5000.0)
                .build();

        mockMvc.perform(post("/api/airports")
                        .header("Authorization", "Bearer " + userToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(airport)))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("Unauthenticated request to admin endpoint returns 401")
    void testUnauthenticatedAdminEndpoint() throws Exception {
        AirportDTO airport = AirportDTO.builder()
                .icaoCode("KTS3")
                .name("Test Airport 3")
                .elevationFt(100.0)
                .runwayHeading(90)
                .runwayLengthFt(5000.0)
                .build();

        mockMvc.perform(post("/api/airports")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(airport)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("Admin can update airport (PUT /api/airports/{id})")
    void testAdminCanUpdateAirport() throws Exception {
        // First create as admin
        AirportDTO airport = AirportDTO.builder()
                .icaoCode("KTS4")
                .name("Test Airport 4")
                .elevationFt(100.0)
                .runwayHeading(90)
                .runwayLengthFt(5000.0)
                .build();

        String response = mockMvc.perform(post("/api/airports")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(airport)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        AirportDTO created = objectMapper.readValue(response, AirportDTO.class);

        // Now update
        AirportDTO updated = AirportDTO.builder()
                .id(created.getId())
                .icaoCode("KTS4")
                .name("Updated Airport 4")
                .elevationFt(200.0)
                .runwayHeading(180)
                .runwayLengthFt(6000.0)
                .build();

        mockMvc.perform(put("/api/airports/" + created.getId())
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updated)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Updated Airport 4"));
    }

    @Test
    @DisplayName("Regular user cannot update airport (403)")
    void testUserCannotUpdateAirport() throws Exception {
        // Create airport first as admin
        AirportDTO airport = AirportDTO.builder()
                .icaoCode("KTS5")
                .name("Test Airport 5")
                .elevationFt(100.0)
                .runwayHeading(90)
                .runwayLengthFt(5000.0)
                .build();

        String response = mockMvc.perform(post("/api/airports")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(airport)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        AirportDTO created = objectMapper.readValue(response, AirportDTO.class);

        // Try to update as regular user
        AirportDTO updated = AirportDTO.builder()
                .id(created.getId())
                .icaoCode("KTS5")
                .name("Hacked Airport")
                .elevationFt(100.0)
                .runwayHeading(90)
                .runwayLengthFt(5000.0)
                .build();

        mockMvc.perform(put("/api/airports/" + created.getId())
                        .header("Authorization", "Bearer " + userToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updated)))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("Admin can delete airport (DELETE /api/airports/{id})")
    void testAdminCanDeleteAirport() throws Exception {
        AirportDTO airport = AirportDTO.builder()
                .icaoCode("KTS6")
                .name("Test Airport 6")
                .elevationFt(100.0)
                .runwayHeading(90)
                .runwayLengthFt(5000.0)
                .build();

        String response = mockMvc.perform(post("/api/airports")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(airport)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        AirportDTO created = objectMapper.readValue(response, AirportDTO.class);

        mockMvc.perform(delete("/api/airports/" + created.getId())
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isNoContent());
    }

    @Test
    @DisplayName("Regular user cannot delete airport (403)")
    void testUserCannotDeleteAirport() throws Exception {
        AirportDTO airport = AirportDTO.builder()
                .icaoCode("KTS7")
                .name("Test Airport 7")
                .elevationFt(100.0)
                .runwayHeading(90)
                .runwayLengthFt(5000.0)
                .build();

        String response = mockMvc.perform(post("/api/airports")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(airport)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        AirportDTO created = objectMapper.readValue(response, AirportDTO.class);

        mockMvc.perform(delete("/api/airports/" + created.getId())
                        .header("Authorization", "Bearer " + userToken))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("Admin can manage aircraft profiles (POST, PUT, DELETE)")
    void testAdminAircraftManagement() throws Exception {
        // Create
        String createJson = """
                {"name":"Test Aircraft","maxCrosswindKt":20,"minVisibilitySm":3.0,"requiredRunwayLengthFt":2000.0}
                """;

        String response = mockMvc.perform(post("/api/aircraft")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createJson))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        // Extract ID from response
        Long id = objectMapper.readTree(response).get("id").asLong();

        // Update
        String updateJson = """
                {"name":"Updated Aircraft","maxCrosswindKt":25,"minVisibilitySm":2.0,"requiredRunwayLengthFt":2500.0}
                """;

        mockMvc.perform(put("/api/aircraft/" + id)
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updateJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Updated Aircraft"));

        // Delete
        mockMvc.perform(delete("/api/aircraft/" + id)
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isNoContent());
    }

    @Test
    @DisplayName("Regular user cannot manage aircraft profiles (403)")
    void testUserCannotManageAircraft() throws Exception {
        String createJson = """
                {"name":"Test Aircraft","maxCrosswindKt":20,"minVisibilitySm":3.0,"requiredRunwayLengthFt":2000.0}
                """;

        mockMvc.perform(post("/api/aircraft")
                        .header("Authorization", "Bearer " + userToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createJson))
                .andExpect(status().isForbidden());
    }
}
