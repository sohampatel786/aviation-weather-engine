package com.weatherrisk.controller;

import com.weatherrisk.dto.AirportDTO;
import com.weatherrisk.entity.Airport;
import com.weatherrisk.service.AirportService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AirportController.class)
@AutoConfigureMockMvc(addFilters = false)
@DisplayName("AirportController Integration Tests (MockMvc)")
class AirportControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private AirportService airportService;

    @MockBean
    private com.weatherrisk.security.JwtUtils jwtUtils;

    @MockBean
    private com.weatherrisk.security.UserDetailsServiceImpl userDetailsService;

    @MockBean
    private com.weatherrisk.security.AuthEntryPointJwt authEntryPointJwt;

    @MockBean
    private com.weatherrisk.security.CustomAccessDeniedHandler customAccessDeniedHandler;

    @MockBean
    private com.weatherrisk.security.AuthTokenFilter authTokenFilter;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @DisplayName("GET /api/airports returns 200 OK with list of airports")
    void testGetAllAirports() throws Exception {
        AirportDTO airport1 = AirportDTO.builder()
                .id(1L)
                .icaoCode("KATL")
                .name("Hartsfield-Jackson Atlanta International")
                .elevationFt(1026.0)
                .runwayHeading(90)
                .runwayLengthFt(12390.0)
                .build();

        AirportDTO airport2 = AirportDTO.builder()
                .id(2L)
                .icaoCode("KJFK")
                .name("John F. Kennedy International Airport")
                .elevationFt(13.0)
                .runwayHeading(225)
                .runwayLengthFt(14511.0)
                .build();

        when(airportService.getAllAirports()).thenReturn(List.of(airport1, airport2));

        mockMvc.perform(get("/api/airports")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].icaoCode").value("KATL"))
                .andExpect(jsonPath("$[0].name").value("Hartsfield-Jackson Atlanta International"))
                .andExpect(jsonPath("$[1].icaoCode").value("KJFK"))
                .andExpect(jsonPath("$[1].name").value("John F. Kennedy International Airport"));

        verify(airportService, times(1)).getAllAirports();
    }

    @Test
    @DisplayName("GET /api/airports/{id} returns 200 OK with single airport")
    void testGetAirportById() throws Exception {
        AirportDTO airport = AirportDTO.builder()
                .id(1L)
                .icaoCode("KATL")
                .name("Hartsfield-Jackson Atlanta International")
                .elevationFt(1026.0)
                .runwayHeading(90)
                .runwayLengthFt(12390.0)
                .build();

        when(airportService.getAirportById(1L)).thenReturn(airport);

        mockMvc.perform(get("/api/airports/1")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.icaoCode").value("KATL"))
                .andExpect(jsonPath("$.name").value("Hartsfield-Jackson Atlanta International"))
                .andExpect(jsonPath("$.elevationFt").value(1026.0))
                .andExpect(jsonPath("$.runwayHeading").value(90))
                .andExpect(jsonPath("$.runwayLengthFt").value(12390.0));
    }

    @Test
    @DisplayName("GET /api/airports/icao/{icaoCode} returns 200 OK")
    void testGetAirportByIcaoCode() throws Exception {
        AirportDTO airport = AirportDTO.builder()
                .id(1L)
                .icaoCode("KATL")
                .name("Hartsfield-Jackson Atlanta International")
                .elevationFt(1026.0)
                .runwayHeading(90)
                .runwayLengthFt(12390.0)
                .build();

        when(airportService.getAirportByIcaoCode("KATL")).thenReturn(airport);

        mockMvc.perform(get("/api/airports/icao/KATL")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.icaoCode").value("KATL"));
    }

    @Test
    @DisplayName("POST /api/airports creates airport and returns 201 CREATED")
    void testCreateAirport() throws Exception {
        AirportDTO input = AirportDTO.builder()
                .icaoCode("KORD")
                .name("Chicago O'Hare International Airport")
                .elevationFt(672.0)
                .runwayHeading(100)
                .runwayLengthFt(10005.0)
                .build();

        AirportDTO saved = AirportDTO.builder()
                .id(3L)
                .icaoCode("KORD")
                .name("Chicago O'Hare International Airport")
                .elevationFt(672.0)
                .runwayHeading(100)
                .runwayLengthFt(10005.0)
                .build();

        when(airportService.createAirport(any(AirportDTO.class))).thenReturn(saved);

        mockMvc.perform(post("/api/airports")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(input)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(3))
                .andExpect(jsonPath("$.icaoCode").value("KORD"))
                .andExpect(jsonPath("$.name").value("Chicago O'Hare International Airport"));

        verify(airportService, times(1)).createAirport(any(AirportDTO.class));
    }

    @Test
    @DisplayName("PUT /api/airports/{id} updates airport and returns 200 OK")
    void testUpdateAirport() throws Exception {
        AirportDTO updated = AirportDTO.builder()
                .id(1L)
                .icaoCode("KATL")
                .name("Hartsfield-Jackson Atlanta International (Updated)")
                .elevationFt(1026.0)
                .runwayHeading(270)
                .runwayLengthFt(12390.0)
                .build();

        when(airportService.updateAirport(eq(1L), any(AirportDTO.class))).thenReturn(updated);

        mockMvc.perform(put("/api/airports/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updated)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Hartsfield-Jackson Atlanta International (Updated)"))
                .andExpect(jsonPath("$.runwayHeading").value(270));
    }

    @Test
    @DisplayName("DELETE /api/airports/{id} deletes airport and returns 204 NO CONTENT")
    void testDeleteAirport() throws Exception {
        doNothing().when(airportService).deleteAirport(1L);

        mockMvc.perform(delete("/api/airports/1"))
                .andExpect(status().isNoContent());

        verify(airportService, times(1)).deleteAirport(1L);
    }
}