package com.weatherrisk.service;

import com.aviation.core.calc.CrosswindCalculator;
import com.aviation.core.calc.RunwayLengthCalculator;
import com.aviation.core.model.CrosswindResult;
import com.aviation.core.model.MetarData;
import com.aviation.core.model.RunwaySufficiencyResult;
import com.aviation.core.model.RiskStatus;
import com.weatherrisk.dto.RiskEvaluationRequestDTO;
import com.weatherrisk.dto.RiskEvaluationResponseDTO;
import com.weatherrisk.dto.RiskResultDTO;
import com.weatherrisk.entity.AircraftProfile;
import com.weatherrisk.entity.Airport;
import com.weatherrisk.entity.WeatherReading;
import com.weatherrisk.entity.enums.CrosswindRiskStatus;
import com.weatherrisk.entity.enums.RunwaySufficiencyStatus;
import com.weatherrisk.mapper.RiskResultMapper;
import com.weatherrisk.mapper.WeatherReadingMapper;
import com.weatherrisk.repository.AircraftProfileRepository;
import com.weatherrisk.repository.AirportRepository;
import com.weatherrisk.repository.RiskResultRepository;
import com.weatherrisk.repository.WeatherReadingRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("WeatherRiskService Unit Tests (Mockito)")
class WeatherRiskServiceTest {

    @Mock
    private AirportRepository airportRepository;

    @Mock
    private AircraftProfileRepository aircraftProfileRepository;

    @Mock
    private WeatherReadingRepository weatherReadingRepository;

    @Mock
    private RiskResultRepository riskResultRepository;

    @Mock
    private NoaaWeatherService noaaWeatherService;

    @Mock
    private CrosswindCalculator crosswindCalculator;

    @Mock
    private RunwayLengthCalculator runwayLengthCalculator;

    @Mock
    private WeatherReadingMapper weatherReadingMapper;

    @Mock
    private RiskResultMapper riskResultMapper;

    @InjectMocks
    private WeatherRiskService weatherRiskService;

    @Captor
    private ArgumentCaptor<WeatherReading> weatherReadingCaptor;

    @Captor
    private ArgumentCaptor<com.weatherrisk.entity.RiskResult> riskResultCaptor;

    private Airport testAirport;
    private AircraftProfile testProfile;
    private MetarData testMetar;
    private CrosswindResult testCrosswindResult;
    private RunwaySufficiencyResult testRunwayResult;

    @BeforeEach
    void setUp() {
        // Create test airport
        testAirport = Airport.builder()
                .id(1L)
                .icaoCode("KATL")
                .name("Hartsfield-Jackson Atlanta International")
                .elevationFt(1026.0)
                .runwayHeading(90)
                .runwayLengthFt(12390.0)
                .build();

        // Create test aircraft profile
        testProfile = AircraftProfile.builder()
                .id(1L)
                .name("Cessna 172 Skyhawk")
                .maxCrosswindKt(15)
                .minVisibilitySm(3.0)
                .requiredRunwayLengthFt(1625.0)
                .build();

        // Create test METAR data
        testMetar = new MetarData();
        testMetar.setIcaoCode("KATL");
        testMetar.setRawMetar("METAR KATL 031200Z 22010KT 10SM CLR 25/15 A3005");
        testMetar.setWindDirection(220);
        testMetar.setWindSpeedKt(10);
        testMetar.setGustSpeedKt(null);
        testMetar.setVisibilitySm(10.0);
        testMetar.setTempC(25);
        testMetar.setDewpointC(15);
        testMetar.setAltimeterInHg(30.05);
        testMetar.setVariableWind(false);
        testMetar.setCalm(false);

        // Create test crosswind result
        testCrosswindResult = new CrosswindResult();
        testCrosswindResult.setCrosswindKt(9.4);
        testCrosswindResult.setHeadwindKt(3.4);
        testCrosswindResult.setGustCrosswindKt(null);
        testCrosswindResult.setStatus(RiskStatus.SAFE);
        testCrosswindResult.setReason("Crosswind 9.4 kt on runway 09 (heading 090°, wind from 220°). Well within aircraft limit of 15 kt.");
        testCrosswindResult.setUncertainWind(false);

        // Create test runway result
        testRunwayResult = new RunwaySufficiencyResult();
        testRunwayResult.setStatus(RiskStatus.SAFE);
        testRunwayResult.setReason("Runway length is SUFFICIENT: Available 12390.0 ft provides 660.5% safety margin over required 1625.0 ft.");
        testRunwayResult.setAdjustedRequiredLengthFt(1625.0);
    }

    @Test
    @DisplayName("evaluateRisk: Uses live NOAA data and persists WeatherReading + RiskResult with Physics")
    void testEvaluateRiskWithLiveNoaaData() {
        // Arrange
        RiskEvaluationRequestDTO request = RiskEvaluationRequestDTO.builder()
                .icaoCode("KATL")
                .aircraftProfileId(1L)
                .build();

        when(airportRepository.findByIcaoCode("KATL")).thenReturn(Optional.of(testAirport));
        when(aircraftProfileRepository.findById(1L)).thenReturn(Optional.of(testProfile));
        when(noaaWeatherService.fetchLiveMetar("KATL")).thenReturn(testMetar);
        when(crosswindCalculator.calculate(any(), anyInt(), anyInt())).thenReturn(testCrosswindResult);
        when(runwayLengthCalculator.calculateWithPhysics(anyDouble(), anyDouble(), anyDouble(), anyDouble(), anyDouble(), anyDouble()))
                .thenReturn(testRunwayResult);
        when(weatherReadingMapper.toDTO(any())).thenReturn(new com.weatherrisk.dto.WeatherReadingDTO());
        when(weatherReadingRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(riskResultRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        // Act
        RiskEvaluationResponseDTO response = weatherRiskService.evaluateRisk(request);

        // Assert
        assertNotNull(response);
        assertEquals("KATL", response.getIcaoCode());
        assertEquals("Hartsfield-Jackson Atlanta International", response.getAirportName());
        assertEquals("Cessna 172 Skyhawk", response.getAircraftName());
        assertEquals(CrosswindRiskStatus.SAFE, response.getCrosswindStatus());
        assertEquals(RunwaySufficiencyStatus.SUFFICIENT, response.getRunwaySufficiencyStatus());
        assertTrue(response.getLiveDataUsed());
        assertNotNull(response.getDensityAltitudeFt());
        assertNotNull(response.getPressureAltitudeFt());
        assertNotNull(response.getCrabAngleDeg());

        // Verify WeatherReading persisted
        verify(weatherReadingRepository).save(weatherReadingCaptor.capture());
        WeatherReading savedReading = weatherReadingCaptor.getValue();
        assertEquals(testAirport, savedReading.getAirport());
        assertEquals("220", savedReading.getWindDirection());
        assertEquals(10, savedReading.getWindSpeedKt());
        assertEquals(10.0, savedReading.getVisibilitySm());

        // Verify RiskResult persisted
        verify(riskResultRepository).save(riskResultCaptor.capture());
        com.weatherrisk.entity.RiskResult savedResult = riskResultCaptor.getValue();
        assertEquals(savedReading, savedResult.getWeatherReading());
        assertEquals(testProfile, savedResult.getAircraftProfile());
        assertEquals(9.4, savedResult.getCrosswindKt());
        assertEquals(CrosswindRiskStatus.SAFE, savedResult.getCrosswindStatus());
        assertEquals(RunwaySufficiencyStatus.SUFFICIENT, savedResult.getRunwaySufficiencyStatus());
        assertNotNull(savedResult.getEvaluatedAt());
        assertNotNull(savedResult.getDensityAltitudeFt());
    }

    @Test
    @DisplayName("evaluateRisk: Falls back to historical DB data when NOAA is unavailable")
    void testEvaluateRiskFallbackToHistoricalData() {
        // Arrange
        RiskEvaluationRequestDTO request = RiskEvaluationRequestDTO.builder()
                .icaoCode("KATL")
                .aircraftProfileId(1L)
                .build();

        WeatherReading historicalReading = WeatherReading.builder()
                .id(99L)
                .airport(testAirport)
                .timestamp(LocalDateTime.now().minusHours(1))
                .rawMetar("METAR KATL 031100Z 22010KT 10SM CLR 25/15 A3005")
                .windDirection("220")
                .windSpeedKt(10)
                .gustSpeedKt(null)
                .visibilitySm(10.0)
                .tempC(25)
                .dewpointC(15)
                .altimeterInHg(30.05)
                .build();

        when(airportRepository.findByIcaoCode("KATL")).thenReturn(Optional.of(testAirport));
        when(aircraftProfileRepository.findById(1L)).thenReturn(Optional.of(testProfile));
        when(noaaWeatherService.fetchLiveMetar("KATL")).thenReturn(null); // NOAA unavailable
        when(weatherReadingRepository.findTopByAirportIcaoCodeOrderByTimestampDesc("KATL"))
                .thenReturn(Optional.of(historicalReading));
        when(crosswindCalculator.calculate(any(), anyInt(), anyInt())).thenReturn(testCrosswindResult);
        when(runwayLengthCalculator.calculateWithPhysics(anyDouble(), anyDouble(), anyDouble(), anyDouble(), anyDouble(), anyDouble()))
                .thenReturn(testRunwayResult);
        when(weatherReadingMapper.toDTO(any())).thenReturn(new com.weatherrisk.dto.WeatherReadingDTO());
        when(riskResultRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        // Act
        RiskEvaluationResponseDTO response = weatherRiskService.evaluateRisk(request);

        // Assert
        assertNotNull(response);
        assertFalse(response.getLiveDataUsed(), "Should indicate live data was NOT used");
        assertEquals("KATL", response.getIcaoCode());
        assertEquals(CrosswindRiskStatus.SAFE, response.getCrosswindStatus());
        assertEquals(RunwaySufficiencyStatus.SUFFICIENT, response.getRunwaySufficiencyStatus());
    }

    @Test
    @DisplayName("evaluateRisk: Throws when airport not found")
    void testEvaluateRiskAirportNotFound() {
        RiskEvaluationRequestDTO request = RiskEvaluationRequestDTO.builder()
                .icaoCode("KXXX")
                .aircraftProfileId(1L)
                .build();

        when(airportRepository.findByIcaoCode("KXXX")).thenReturn(Optional.empty());

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> weatherRiskService.evaluateRisk(request));
        assertEquals("Airport not found with ICAO code: KXXX", ex.getMessage());
    }

    @Test
    @DisplayName("evaluateRisk: Throws when aircraft profile not found")
    void testEvaluateRiskAircraftProfileNotFound() {
        RiskEvaluationRequestDTO request = RiskEvaluationRequestDTO.builder()
                .icaoCode("KATL")
                .aircraftProfileId(999L)
                .build();

        when(airportRepository.findByIcaoCode("KATL")).thenReturn(Optional.of(testAirport));
        when(aircraftProfileRepository.findById(999L)).thenReturn(Optional.empty());

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> weatherRiskService.evaluateRisk(request));
        assertEquals("Aircraft profile not found with ID: 999", ex.getMessage());
    }

    @Test
    @DisplayName("evaluateRisk: Throws when NOAA unavailable AND no historical data exists")
    void testEvaluateRiskNoNoaaNoHistory() {
        RiskEvaluationRequestDTO request = RiskEvaluationRequestDTO.builder()
                .icaoCode("KATL")
                .aircraftProfileId(1L)
                .build();

        when(airportRepository.findByIcaoCode("KATL")).thenReturn(Optional.of(testAirport));
        when(aircraftProfileRepository.findById(1L)).thenReturn(Optional.of(testProfile));
        when(noaaWeatherService.fetchLiveMetar("KATL")).thenReturn(null);
        when(weatherReadingRepository.findTopByAirportIcaoCodeOrderByTimestampDesc("KATL"))
                .thenReturn(Optional.empty());

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> weatherRiskService.evaluateRisk(request));
        assertTrue(ex.getMessage().contains("No live NOAA weather or historical observations"));
    }

    @Test
    @DisplayName("evaluateRisk: Maps UNCERTAIN crosswind status for VRB wind")
    void testEvaluateRiskUncertainCrosswind() {
        RiskEvaluationRequestDTO request = RiskEvaluationRequestDTO.builder()
                .icaoCode("KATL")
                .aircraftProfileId(1L)
                .build();

        MetarData vrbMetar = new MetarData();
        vrbMetar.setIcaoCode("KATL");
        vrbMetar.setRawMetar("METAR KATL 031200Z VRB05KT 10SM CLR 25/15 A3005");
        vrbMetar.setVariableWind(true);
        vrbMetar.setWindSpeedKt(5);

        CrosswindResult uncertainResult = new CrosswindResult();
        uncertainResult.setCrosswindKt(3.5);
        uncertainResult.setStatus(RiskStatus.SAFE);
        uncertainResult.setUncertainWind(true);
        uncertainResult.setReason("Variable wind direction (5 kt) — using conservative crosswind estimate of 3.5 kt (moderate uncertainty). Aircraft limit is 15 kt.");

        when(airportRepository.findByIcaoCode("KATL")).thenReturn(Optional.of(testAirport));
        when(aircraftProfileRepository.findById(1L)).thenReturn(Optional.of(testProfile));
        when(noaaWeatherService.fetchLiveMetar("KATL")).thenReturn(vrbMetar);
        when(crosswindCalculator.calculate(any(), anyInt(), anyInt())).thenReturn(uncertainResult);
        when(runwayLengthCalculator.calculateWithPhysics(anyDouble(), anyDouble(), anyDouble(), anyDouble(), anyDouble(), anyDouble()))
                .thenReturn(testRunwayResult);
        when(weatherReadingMapper.toDTO(any())).thenReturn(new com.weatherrisk.dto.WeatherReadingDTO());
        when(riskResultRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(weatherReadingRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        RiskEvaluationResponseDTO response = weatherRiskService.evaluateRisk(request);

        assertEquals(CrosswindRiskStatus.UNCERTAIN, response.getCrosswindStatus());
    }

    @Test
    @DisplayName("evaluateRisk: Maps DANGEROUS crosswind when exceeding aircraft limit")
    void testEvaluateRiskDangerousCrosswind() {
        RiskEvaluationRequestDTO request = RiskEvaluationRequestDTO.builder()
                .icaoCode("KATL")
                .aircraftProfileId(1L)
                .build();

        CrosswindResult dangerousResult = new CrosswindResult();
        dangerousResult.setCrosswindKt(25.0);
        dangerousResult.setStatus(RiskStatus.DANGEROUS);
        dangerousResult.setReason("Crosswind 25.0 kt on runway 09 (heading 090°, wind from 270°). EXCEEDS aircraft demonstrated crosswind limit of 15 kt by 10.0 kt.");

        when(airportRepository.findByIcaoCode("KATL")).thenReturn(Optional.of(testAirport));
        when(aircraftProfileRepository.findById(1L)).thenReturn(Optional.of(testProfile));
        when(noaaWeatherService.fetchLiveMetar("KATL")).thenReturn(testMetar);
        when(crosswindCalculator.calculate(any(), anyInt(), anyInt())).thenReturn(dangerousResult);
        when(runwayLengthCalculator.calculateWithPhysics(anyDouble(), anyDouble(), anyDouble(), anyDouble(), anyDouble(), anyDouble()))
                .thenReturn(testRunwayResult);
        when(weatherReadingMapper.toDTO(any())).thenReturn(new com.weatherrisk.dto.WeatherReadingDTO());
        when(riskResultRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(weatherReadingRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        RiskEvaluationResponseDTO response = weatherRiskService.evaluateRisk(request);

        assertEquals(CrosswindRiskStatus.DANGEROUS, response.getCrosswindStatus());
    }

    @Test
    @DisplayName("evaluateRisk: Maps INSUFFICIENT runway status")
    void testEvaluateRiskInsufficientRunway() {
        RiskEvaluationRequestDTO request = RiskEvaluationRequestDTO.builder()
                .icaoCode("KATL")
                .aircraftProfileId(1L)
                .build();

        Airport shortRunwayAirport = Airport.builder()
                .id(2L)
                .icaoCode("KATL")
                .name("Hartsfield-Jackson Atlanta International")
                .elevationFt(1026.0)
                .runwayHeading(90)
                .runwayLengthFt(1000.0)
                .build();

        RunwaySufficiencyResult insufficientResult = new RunwaySufficiencyResult();
        insufficientResult.setStatus(RiskStatus.DANGEROUS);
        insufficientResult.setReason("INSUFFICIENT RUNWAY: Required 1625.0 ft exceeds available 1000.0 ft by 625.0 ft. Cannot safely operate on this runway.");
        insufficientResult.setAdjustedRequiredLengthFt(1625.0);

        when(airportRepository.findByIcaoCode("KATL")).thenReturn(Optional.of(shortRunwayAirport));
        when(aircraftProfileRepository.findById(1L)).thenReturn(Optional.of(testProfile));
        when(noaaWeatherService.fetchLiveMetar("KATL")).thenReturn(testMetar);
        when(crosswindCalculator.calculate(any(), anyInt(), anyInt())).thenReturn(testCrosswindResult);
        when(runwayLengthCalculator.calculateWithPhysics(anyDouble(), anyDouble(), anyDouble(), anyDouble(), anyDouble(), anyDouble()))
                .thenReturn(insufficientResult);
        when(weatherReadingMapper.toDTO(any())).thenReturn(new com.weatherrisk.dto.WeatherReadingDTO());
        when(riskResultRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(weatherReadingRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        RiskEvaluationResponseDTO response = weatherRiskService.evaluateRisk(request);

        assertEquals(RunwaySufficiencyStatus.INSUFFICIENT, response.getRunwaySufficiencyStatus());
    }

    @Test
    @DisplayName("evaluateRisk: Validates required request fields")
    void testEvaluateRiskMissingFields() {
        RiskEvaluationRequestDTO request1 = RiskEvaluationRequestDTO.builder()
                .aircraftProfileId(1L)
                .build();

        assertThrows(IllegalArgumentException.class, () -> weatherRiskService.evaluateRisk(request1));

        RiskEvaluationRequestDTO request2 = RiskEvaluationRequestDTO.builder()
                .icaoCode("KATL")
                .build();

        assertThrows(IllegalArgumentException.class, () -> weatherRiskService.evaluateRisk(request2));
    }

    @Test
    @DisplayName("getEvaluationHistory: Returns paginated evaluation records")
    void testGetEvaluationHistory() {
        Pageable pageable = PageRequest.of(0, 10);
        com.weatherrisk.entity.RiskResult entity = com.weatherrisk.entity.RiskResult.builder()
                .id(100L)
                .crosswindKt(12.0)
                .crosswindStatus(CrosswindRiskStatus.SAFE)
                .runwaySufficiencyStatus(RunwaySufficiencyStatus.SUFFICIENT)
                .reasons("SAFE")
                .evaluatedAt(LocalDateTime.now())
                .densityAltitudeFt(2400)
                .build();

        Page<com.weatherrisk.entity.RiskResult> page = new PageImpl<>(List.of(entity));
        when(riskResultRepository.findAllByOrderByEvaluatedAtDesc(pageable)).thenReturn(page);
        when(riskResultMapper.toDTO(entity)).thenReturn(RiskResultDTO.builder().id(100L).densityAltitudeFt(2400).build());

        Page<RiskResultDTO> resultPage = weatherRiskService.getEvaluationHistory(null, pageable);

        assertNotNull(resultPage);
        assertEquals(1, resultPage.getContent().size());
        assertEquals(2400, resultPage.getContent().get(0).getDensityAltitudeFt());
    }

    @Test
    @DisplayName("getEvaluationById: Returns single risk record by ID")
    void testGetEvaluationById() {
        com.weatherrisk.entity.RiskResult entity = com.weatherrisk.entity.RiskResult.builder()
                .id(50L)
                .crosswindKt(8.0)
                .densityAltitudeFt(1500)
                .build();

        when(riskResultRepository.findById(50L)).thenReturn(Optional.of(entity));
        when(riskResultMapper.toDTO(entity)).thenReturn(RiskResultDTO.builder().id(50L).densityAltitudeFt(1500).build());

        RiskResultDTO dto = weatherRiskService.getEvaluationById(50L);

        assertNotNull(dto);
        assertEquals(50L, dto.getId());
        assertEquals(1500, dto.getDensityAltitudeFt());
    }
}