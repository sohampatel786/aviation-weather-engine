package com.weatherrisk.controller;

import com.weatherrisk.dto.RiskEvaluationResponseDTO;
import com.weatherrisk.dto.RouteRiskRequestDTO;
import com.weatherrisk.dto.RouteRiskResponseDTO;
import com.weatherrisk.entity.enums.CrosswindRiskStatus;
import com.weatherrisk.entity.enums.RunwaySufficiencyStatus;
import com.weatherrisk.service.RouteRiskService;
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
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(RouteRiskController.class)
@AutoConfigureMockMvc(addFilters = false)
@DisplayName("RouteRiskController Integration Tests (MockMvc)")
class RouteRiskControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private RouteRiskService routeRiskService;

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
    @DisplayName("POST /api/route/evaluate returns 200 OK with route risk assessment")
    void testEvaluateRoute() throws Exception {
        RouteRiskRequestDTO request = RouteRiskRequestDTO.builder()
                .icaoCodes(List.of("KJFK", "KATL", "KORD"))
                .aircraftProfileId(1L)
                .build();

        // Mock leg evaluations
        RiskEvaluationResponseDTO leg1 = RiskEvaluationResponseDTO.builder()
                .icaoCode("KJFK")
                .airportName("John F. Kennedy International Airport")
                .aircraftName("Cessna 172 Skyhawk")
                .crosswindKt(8.5)
                .crosswindStatus(CrosswindRiskStatus.SAFE)
                .runwaySufficiencyStatus(RunwaySufficiencyStatus.SUFFICIENT)
                .reasons("Crosswind SAFE | Runway SUFFICIENT")
                .liveDataUsed(true)
                .build();

        RiskEvaluationResponseDTO leg2 = RiskEvaluationResponseDTO.builder()
                .icaoCode("KATL")
                .airportName("Hartsfield-Jackson Atlanta International")
                .aircraftName("Cessna 172 Skyhawk")
                .crosswindKt(12.0)
                .crosswindStatus(CrosswindRiskStatus.CAUTION)
                .runwaySufficiencyStatus(RunwaySufficiencyStatus.SUFFICIENT)
                .reasons("Crosswind CAUTION | Runway SUFFICIENT")
                .liveDataUsed(true)
                .build();

        RiskEvaluationResponseDTO leg3 = RiskEvaluationResponseDTO.builder()
                .icaoCode("KORD")
                .airportName("Chicago O'Hare International Airport")
                .aircraftName("Cessna 172 Skyhawk")
                .crosswindKt(5.0)
                .crosswindStatus(CrosswindRiskStatus.SAFE)
                .runwaySufficiencyStatus(RunwaySufficiencyStatus.SUFFICIENT)
                .reasons("Crosswind SAFE | Runway SUFFICIENT")
                .liveDataUsed(false)
                .build();

        RouteRiskResponseDTO response = RouteRiskResponseDTO.builder()
                .aircraftName("Cessna 172 Skyhawk")
                .legEvaluations(List.of(leg1, leg2, leg3))
                .overallRiskLevel("CAUTION")
                .routeSummary("Route risk evaluation for 3 airport(s). Overall Route Status: CAUTION. [KJFK: Crosswind SAFE (8.5 kt), Runway SUFFICIENT] [KATL: Crosswind CAUTION (12.0 kt), Runway SUFFICIENT] [KORD: Crosswind SAFE (5.0 kt), Runway SUFFICIENT]")
                .build();

        when(routeRiskService.evaluateRoute(any(RouteRiskRequestDTO.class))).thenReturn(response);

        mockMvc.perform(post("/api/route/evaluate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request))
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.aircraftName").value("Cessna 172 Skyhawk"))
                .andExpect(jsonPath("$.legEvaluations.length()").value(3))
                .andExpect(jsonPath("$.legEvaluations[0].icaoCode").value("KJFK"))
                .andExpect(jsonPath("$.legEvaluations[1].icaoCode").value("KATL"))
                .andExpect(jsonPath("$.legEvaluations[2].icaoCode").value("KORD"))
                .andExpect(jsonPath("$.overallRiskLevel").value("CAUTION"))
                .andExpect(jsonPath("$.routeSummary").exists());

        verify(routeRiskService, times(1)).evaluateRoute(any(RouteRiskRequestDTO.class));
    }

    @Test
    @DisplayName("POST /api/route/evaluate with DANGEROUS leg returns overall DANGEROUS")
    void testEvaluateRouteWithDangerousLeg() throws Exception {
        RouteRiskRequestDTO request = RouteRiskRequestDTO.builder()
                .icaoCodes(List.of("KATL", "KSFO"))
                .aircraftProfileId(1L)
                .build();

        RiskEvaluationResponseDTO safeLeg = RiskEvaluationResponseDTO.builder()
                .icaoCode("KATL")
                .airportName("Hartsfield-Jackson Atlanta International")
                .aircraftName("Cessna 172 Skyhawk")
                .crosswindKt(8.0)
                .crosswindStatus(CrosswindRiskStatus.SAFE)
                .runwaySufficiencyStatus(RunwaySufficiencyStatus.SUFFICIENT)
                .reasons("Crosswind SAFE | Runway SUFFICIENT")
                .liveDataUsed(true)
                .build();

        RiskEvaluationResponseDTO dangerousLeg = RiskEvaluationResponseDTO.builder()
                .icaoCode("KSFO")
                .airportName("San Francisco International Airport")
                .aircraftName("Cessna 172 Skyhawk")
                .crosswindKt(20.0)
                .crosswindStatus(CrosswindRiskStatus.DANGEROUS)
                .runwaySufficiencyStatus(RunwaySufficiencyStatus.INSUFFICIENT)
                .reasons("Crosswind DANGEROUS | Runway INSUFFICIENT")
                .liveDataUsed(true)
                .build();

        RouteRiskResponseDTO response = RouteRiskResponseDTO.builder()
                .aircraftName("Cessna 172 Skyhawk")
                .legEvaluations(List.of(safeLeg, dangerousLeg))
                .overallRiskLevel("DANGEROUS")
                .routeSummary("Route risk evaluation for 2 airport(s). Overall Route Status: DANGEROUS. [KATL: Crosswind SAFE (8.0 kt), Runway SUFFICIENT] [KSFO: Crosswind DANGEROUS (20.0 kt), Runway INSUFFICIENT]")
                .build();

        when(routeRiskService.evaluateRoute(any(RouteRiskRequestDTO.class))).thenReturn(response);

        mockMvc.perform(post("/api/route/evaluate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request))
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.overallRiskLevel").value("DANGEROUS"))
                .andExpect(jsonPath("$.legEvaluations.length()").value(2))
                .andExpect(jsonPath("$.legEvaluations[1].crosswindStatus").value("DANGEROUS"))
                .andExpect(jsonPath("$.legEvaluations[1].runwaySufficiencyStatus").value("INSUFFICIENT"));
    }

    @Test
    @DisplayName("POST /api/route/evaluate with empty ICAO list returns 400")
    void testEvaluateRouteEmptyList() throws Exception {
        RouteRiskRequestDTO request = RouteRiskRequestDTO.builder()
                .icaoCodes(List.of())
                .aircraftProfileId(1L)
                .build();

        when(routeRiskService.evaluateRoute(any(RouteRiskRequestDTO.class)))
                .thenThrow(new IllegalArgumentException("Route must contain at least one airport ICAO code"));

        mockMvc.perform(post("/api/route/evaluate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value("BAD_REQUEST"))
                .andExpect(jsonPath("$.message").value("Route must contain at least one airport ICAO code"));
    }

    @Test
    @DisplayName("POST /api/route/evaluate with missing aircraftProfileId returns 400")
    void testEvaluateRouteMissingAircraftId() throws Exception {
        RouteRiskRequestDTO request = RouteRiskRequestDTO.builder()
                .icaoCodes(List.of("KATL"))
                .aircraftProfileId(null)
                .build();

        when(routeRiskService.evaluateRoute(any(RouteRiskRequestDTO.class)))
                .thenThrow(new IllegalArgumentException("Aircraft profile ID must be provided"));

        mockMvc.perform(post("/api/route/evaluate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value("BAD_REQUEST"))
                .andExpect(jsonPath("$.message").value("Aircraft profile ID must be provided"));
    }
}