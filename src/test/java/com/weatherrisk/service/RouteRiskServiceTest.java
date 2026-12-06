package com.weatherrisk.service;

import com.weatherrisk.dto.*;
import com.weatherrisk.entity.AircraftProfile;
import com.weatherrisk.entity.Airport;
import com.weatherrisk.entity.enums.CrosswindRiskStatus;
import com.weatherrisk.entity.enums.RunwaySufficiencyStatus;
import com.weatherrisk.repository.AircraftProfileRepository;
import com.weatherrisk.repository.AirportRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("RouteRiskService Aerodynamic Navigation & Fuel Tests")
class RouteRiskServiceTest {

    @Mock
    private WeatherRiskService weatherRiskService;

    @Mock
    private AirportRepository airportRepository;

    @Mock
    private AircraftProfileRepository aircraftProfileRepository;

    @InjectMocks
    private RouteRiskService routeRiskService;

    @Test
    @DisplayName("Evaluate multi-leg route computes performance, winds aloft, fuel plan and vertical profile")
    void testEvaluateRouteCalculatesPerformance() {
        // Setup aircraft
        AircraftProfile b737 = AircraftProfile.builder()
                .id(1L)
                .name("Boeing 737-800")
                .maxCrosswindKt(33)
                .requiredRunwayLengthFt(5000.0)
                .cruiseSpeedKt(450.0)
                .fuelFlowKgPerHour(2400.0)
                .cruiseAltitudeFt(36000.0)
                .climbRateFpm(2500.0)
                .descentRateFpm(1800.0)
                .build();

        when(aircraftProfileRepository.findById(1L)).thenReturn(Optional.of(b737));

        // Setup airports (Delhi -> Mumbai)
        Airport vidp = Airport.builder()
                .icaoCode("VIDP")
                .name("Indira Gandhi International, Delhi")
                .latitude(28.5562)
                .longitude(77.1000)
                .elevationFt(777.0)
                .build();

        Airport vabb = Airport.builder()
                .icaoCode("VABB")
                .name("Chhatrapati Shivaji Maharaj, Mumbai")
                .latitude(19.0896)
                .longitude(72.8656)
                .elevationFt(39.0)
                .build();

        when(airportRepository.findByIcaoCode("VIDP")).thenReturn(Optional.of(vidp));
        when(airportRepository.findByIcaoCode("VABB")).thenReturn(Optional.of(vabb));

        // Setup leg weather evaluations
        RiskEvaluationResponseDTO evalVidp = RiskEvaluationResponseDTO.builder()
                .icaoCode("VIDP")
                .airportName("Delhi")
                .aircraftName("Boeing 737-800")
                .crosswindKt(8.0)
                .crosswindStatus(CrosswindRiskStatus.SAFE)
                .runwaySufficiencyStatus(RunwaySufficiencyStatus.SUFFICIENT)
                .weather(WeatherReadingDTO.builder()
                        .windDirection("270")
                        .windSpeedKt(15)
                        .tempC(32)
                        .rawMetar("METAR VIDP 051200Z 27015KT 6000 FEW030 32/20 Q1008")
                        .build())
                .build();

        RiskEvaluationResponseDTO evalVabb = RiskEvaluationResponseDTO.builder()
                .icaoCode("VABB")
                .airportName("Mumbai")
                .aircraftName("Boeing 737-800")
                .crosswindKt(12.0)
                .crosswindStatus(CrosswindRiskStatus.SAFE)
                .runwaySufficiencyStatus(RunwaySufficiencyStatus.SUFFICIENT)
                .weather(WeatherReadingDTO.builder()
                        .windDirection("240")
                        .windSpeedKt(18)
                        .tempC(30)
                        .rawMetar("METAR VABB 051200Z 24018KT 8000 SCT025 30/24 Q1010")
                        .build())
                .build();

        when(weatherRiskService.evaluateRisk(any(RiskEvaluationRequestDTO.class)))
                .thenReturn(evalVidp)
                .thenReturn(evalVabb);

        RouteRiskRequestDTO request = RouteRiskRequestDTO.builder()
                .icaoCodes(List.of("VIDP", "VABB"))
                .aircraftProfileId(1L)
                .build();

        RouteRiskResponseDTO response = routeRiskService.evaluateRoute(request);

        assertNotNull(response);
        assertEquals("SAFE", response.getOverallRiskLevel());
        assertNotNull(response.getPerformance());

        RoutePerformanceDTO perf = response.getPerformance();
        assertTrue(perf.getTotalDistanceNm() > 500, "Delhi to Mumbai distance > 500 NM");
        assertTrue(perf.getTotalEteMinutes() > 45, "Flight time > 45 min");
        assertNotNull(perf.getTotalFlightTimeFormatted());
        assertTrue(perf.getTripCruiseFuelKg() > 1500, "Trip fuel burn > 1500 kg");
        assertTrue(perf.getTotalRampFuelRequiredKg() > 4000, "Total ramp fuel includes reserves");
        assertNotNull(perf.getFuelEnduranceFormatted());

        // Verify leg performances
        assertEquals(1, perf.getLegPerformances().size());
        RouteLegPerformanceDTO leg1 = perf.getLegPerformances().get(0);
        assertEquals("VIDP", leg1.getFromIcao());
        assertEquals("VABB", leg1.getToIcao());
        assertTrue(leg1.getTrueAirspeedKt() > 450);
        assertTrue(leg1.getGroundspeedKt() > 0);
        assertTrue(leg1.getFreezingLevelFt() > 0);

        // Verify vertical profile waypoints
        assertNotNull(perf.getVerticalProfile());
        assertFalse(perf.getVerticalProfile().isEmpty());
        assertEquals("VIDP (DEP)", perf.getVerticalProfile().get(0).getLabel());
    }

    @Test
    @DisplayName("Evaluate route with invalid request throws IllegalArgumentException")
    void testEvaluateRouteInvalidRequest() {
        assertThrows(IllegalArgumentException.class, () ->
                routeRiskService.evaluateRoute(null));

        assertThrows(IllegalArgumentException.class, () ->
                routeRiskService.evaluateRoute(RouteRiskRequestDTO.builder().icaoCodes(List.of()).build()));

        assertThrows(IllegalArgumentException.class, () ->
                routeRiskService.evaluateRoute(RouteRiskRequestDTO.builder().icaoCodes(List.of("VIDP")).aircraftProfileId(null).build()));
    }
}
