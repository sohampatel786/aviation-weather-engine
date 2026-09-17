package com.weatherrisk.service;

import com.aviation.core.calc.AeronauticalPhysicsCalculator;
import com.aviation.core.calc.CrosswindCalculator;
import com.aviation.core.calc.RunwayLengthCalculator;
import com.aviation.core.model.CrosswindResult;
import com.aviation.core.model.MetarData;
import com.aviation.core.model.RunwaySufficiencyResult;
import com.weatherrisk.dto.RiskEvaluationRequestDTO;
import com.weatherrisk.dto.RiskEvaluationResponseDTO;
import com.weatherrisk.dto.RiskResultDTO;
import com.weatherrisk.entity.AircraftProfile;
import com.weatherrisk.entity.Airport;
import com.weatherrisk.entity.RiskResult;
import com.weatherrisk.entity.WeatherReading;
import com.weatherrisk.entity.enums.CrosswindRiskStatus;
import com.weatherrisk.entity.enums.RunwaySufficiencyStatus;
import com.weatherrisk.mapper.RiskResultMapper;
import com.weatherrisk.mapper.WeatherReadingMapper;
import com.weatherrisk.repository.AircraftProfileRepository;
import com.weatherrisk.repository.AirportRepository;
import com.weatherrisk.repository.RiskResultRepository;
import com.weatherrisk.repository.WeatherReadingRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Service orchestrating single-airport weather risk evaluation.
 *
 * Evaluation Pipeline:
 * 1. Look up Airport and AircraftProfile from MySQL repositories.
 * 2. Try fetching live METAR from NOAA Aviation Weather API.
 * 3. Fallback to latest database WeatherReading if NOAA API is unreachable/offline.
 * 4. Persist live WeatherReading to MySQL (audit trail).
 * 5. Call Phase 1 CrosswindCalculator (trigonometric wind analysis).
 * 6. Call Phase 1 RunwayLengthCalculator (runway margin comparison).
 * 7. Call Phase 6 AeronauticalPhysicsCalculator (density altitude, wind adjustments, crab angle).
 * 8. Map Phase 1 enum results to Phase 2 JPA enums.
 * 9. Persist RiskResult to MySQL with full physics metrics.
 * 10. Return RiskEvaluationResponseDTO.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class WeatherRiskService {

    private final AirportRepository airportRepository;
    private final AircraftProfileRepository aircraftProfileRepository;
    private final WeatherReadingRepository weatherReadingRepository;
    private final RiskResultRepository riskResultRepository;
    private final NoaaWeatherService noaaWeatherService;
    private final WeatherReadingMapper weatherReadingMapper;
    private final RiskResultMapper riskResultMapper;
    private final CrosswindCalculator crosswindCalculator;
    private final RunwayLengthCalculator runwayLengthCalculator;

    @Transactional
    public RiskEvaluationResponseDTO evaluateRisk(RiskEvaluationRequestDTO request) {
        if (request == null || request.getIcaoCode() == null || request.getAircraftProfileId() == null) {
            throw new IllegalArgumentException("ICAO code and aircraft profile ID must be provided");
        }

        String icaoCode = request.getIcaoCode().trim().toUpperCase();
        Airport airport = airportRepository.findByIcaoCode(icaoCode)
                .orElseThrow(() -> new IllegalArgumentException("Airport not found with ICAO code: " + icaoCode));

        AircraftProfile profile = aircraftProfileRepository.findById(request.getAircraftProfileId())
                .orElseThrow(() -> new IllegalArgumentException("Aircraft profile not found with ID: " + request.getAircraftProfileId()));

        // Step 1: Attempt to fetch live METAR from NOAA API
        MetarData metar = noaaWeatherService.fetchLiveMetar(icaoCode);
        boolean liveDataUsed = (metar != null);
        WeatherReading reading;

        if (liveDataUsed) {
            reading = persistWeatherReading(metar, airport);
        } else {
            log.warn("Live NOAA METAR unavailable for {}. Falling back to database history.", icaoCode);
            reading = weatherReadingRepository.findTopByAirportIcaoCodeOrderByTimestampDesc(icaoCode)
                    .orElseThrow(() -> new IllegalArgumentException(
                            "No live NOAA weather or historical observations found for airport: " + icaoCode));
            metar = convertReadingToMetarData(reading);
        }

        // Step 2: Compute Crosswind Risk via Phase 1 CrosswindCalculator
        int runwayHeading = airport.getRunwayHeading() != null ? airport.getRunwayHeading() : 360;
        CrosswindResult crosswindResult = crosswindCalculator.calculate(
                metar,
                runwayHeading,
                profile.getMaxCrosswindKt()
        );

        // Step 3: Compute Runway Sufficiency via Phase 6 enhanced RunwayLengthCalculator
        double elevation = airport.getElevationFt() != null ? airport.getElevationFt() : 0.0;
        double temp = reading.getTempC() != null ? reading.getTempC() : 15.0;
        double altimeter = reading.getAltimeterInHg() != null ? reading.getAltimeterInHg() : 29.92;
        double actualRunway = airport.getRunwayLengthFt() != null ? airport.getRunwayLengthFt() : 5000.0;
        double headwindComponent = crosswindResult.getHeadwindKt() != null ? crosswindResult.getHeadwindKt() : 0.0;

        RunwaySufficiencyResult runwayResult = runwayLengthCalculator.calculateWithPhysics(
                profile.getRequiredRunwayLengthFt(),
                actualRunway,
                elevation,
                temp,
                altimeter,
                headwindComponent
        );

        // Step 4: Compute Aeronautical Physics Metrics (Phase 6)
        double crosswindComponent = crosswindResult.getCrosswindKt();
        double approachSpeed = estimateApproachSpeed(profile.getName());

        var physicsMetrics = AeronauticalPhysicsCalculator.calculateAllMetrics(
                elevation,
                altimeter,
                temp,
                profile.getRequiredRunwayLengthFt(),
                crosswindComponent,
                headwindComponent,
                approachSpeed
        );

        // Step 5: Map enums to JPA entity types
        CrosswindRiskStatus xwindStatus = mapCrosswindStatus(crosswindResult);
        RunwaySufficiencyStatus runwayStatus = mapRunwayStatus(runwayResult);
        String combinedReasons = "CROSSWIND: " + crosswindResult.getReason() + " | RUNWAY: " + runwayResult.getReason();

        // Step 6: Persist RiskResult to MySQL with full physics metrics
        RiskResult riskResult = RiskResult.builder()
                .weatherReading(reading)
                .aircraftProfile(profile)
                .crosswindKt(crosswindResult.getCrosswindKt())
                .crosswindStatus(xwindStatus)
                .runwaySufficiencyStatus(runwayStatus)
                .reasons(combinedReasons)
                .evaluatedAt(LocalDateTime.now())
                .pressureAltitudeFt(physicsMetrics.pressureAltitudeFt())
                .densityAltitudeFt(physicsMetrics.densityAltitudeFt())
                .isaDeviationC(physicsMetrics.isaDeviationC())
                .adjustedRunwayRequiredFt(physicsMetrics.windAndDaAdjustedRequiredLengthFt())
                .headwindKt(headwindComponent)
                .crabAngleDeg(physicsMetrics.crabAngleDeg())
                .liveDataUsed(liveDataUsed)
                .build();

        riskResultRepository.save(riskResult);

        // Step 7: Return populated DTO with physics metrics
        return RiskEvaluationResponseDTO.builder()
                .id(riskResult.getId())
                .icaoCode(airport.getIcaoCode())
                .airportName(airport.getName())
                .aircraftName(profile.getName())
                .weather(weatherReadingMapper.toDTO(reading))
                .crosswindKt(crosswindResult.getCrosswindKt())
                .crosswindStatus(xwindStatus)
                .runwaySufficiencyStatus(runwayStatus)
                .reasons(combinedReasons)
                .liveDataUsed(liveDataUsed)
                .evaluatedAt(riskResult.getEvaluatedAt())
                .pressureAltitudeFt(physicsMetrics.pressureAltitudeFt())
                .densityAltitudeFt(physicsMetrics.densityAltitudeFt())
                .isaDeviationC(physicsMetrics.isaDeviationC())
                .adjustedRunwayRequiredFt(physicsMetrics.windAndDaAdjustedRequiredLengthFt())
                .headwindKt(headwindComponent)
                .crabAngleDeg(physicsMetrics.crabAngleDeg())
                .build();
    }

    /**
     * Get recent risk evaluation history with optional ICAO filter.
     */
    @Transactional(readOnly = true)
    public Page<RiskResultDTO> getEvaluationHistory(String icaoCode, Pageable pageable) {
        Page<RiskResult> results;
        if (icaoCode != null && !icaoCode.trim().isEmpty()) {
            results = riskResultRepository.findByAirportIcaoCode(icaoCode.trim().toUpperCase(), pageable);
        } else {
            results = riskResultRepository.findAllByOrderByEvaluatedAtDesc(pageable);
        }
        return results.map(riskResultMapper::toDTO);
    }

    /**
     * Get a single risk evaluation result by ID.
     */
    @Transactional(readOnly = true)
    public RiskResultDTO getEvaluationById(Long id) {
        RiskResult result = riskResultRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Evaluation record not found with ID: " + id));
        return riskResultMapper.toDTO(result);
    }

    /**
     * Estimate typical approach speed (Vref) based on aircraft name/category.
     */
    private double estimateApproachSpeed(String aircraftName) {
        if (aircraftName == null) return 130.0;
        String name = aircraftName.toLowerCase();
        if (name.contains("172") || name.contains("cessna") || name.contains("piper") || name.contains("archer") || name.contains("cherokee")) {
            return 65.0;
        }
        if (name.contains("baron") || name.contains("seneca") || name.contains("twin")) {
            return 95.0;
        }
        if (name.contains("king air") || name.contains("tbm") || name.contains("pc-12") || name.contains("caravan")) {
            return 105.0;
        }
        if (name.contains("citation") || name.contains("phenom") || name.contains("mustang") || name.contains("honda")) {
            return 115.0;
        }
        return 130.0;
    }

    private WeatherReading persistWeatherReading(MetarData metar, Airport airport) {
        String windDirStr;
        if (metar.isCalm()) {
            windDirStr = "CALM";
        } else if (metar.isVariableWind() || metar.getWindDirection() == null) {
            windDirStr = "VRB";
        } else {
            windDirStr = String.valueOf(metar.getWindDirection());
        }

        WeatherReading reading = WeatherReading.builder()
                .airport(airport)
                .timestamp(LocalDateTime.now())
                .rawMetar(metar.getRawMetar() != null ? metar.getRawMetar() : "NOAA_OBSERVATION")
                .windDirection(windDirStr)
                .windSpeedKt(metar.getWindSpeedKt())
                .gustSpeedKt(metar.getGustSpeedKt())
                .visibilitySm(metar.getVisibilitySm())
                .tempC(metar.getTempC())
                .dewpointC(metar.getDewpointC())
                .altimeterInHg(metar.getAltimeterInHg())
                .build();

        return weatherReadingRepository.save(reading);
    }

    private MetarData convertReadingToMetarData(WeatherReading reading) {
        MetarData data = new MetarData();
        data.setRawMetar(reading.getRawMetar());
        data.setIcaoCode(reading.getAirport() != null ? reading.getAirport().getIcaoCode() : null);
        data.setWindSpeedKt(reading.getWindSpeedKt());
        data.setGustSpeedKt(reading.getGustSpeedKt());
        data.setVisibilitySm(reading.getVisibilitySm());
        data.setTempC(reading.getTempC());
        data.setDewpointC(reading.getDewpointC());
        data.setAltimeterInHg(reading.getAltimeterInHg());

        if ("CALM".equalsIgnoreCase(reading.getWindDirection())) {
            data.setCalm(true);
            data.setWindDirection(null);
        } else if ("VRB".equalsIgnoreCase(reading.getWindDirection())) {
            data.setVariableWind(true);
            data.setWindDirection(null);
        } else if (reading.getWindDirection() != null) {
            try {
                data.setWindDirection(Integer.parseInt(reading.getWindDirection()));
            } catch (NumberFormatException ignored) {}
        }
        return data;
    }

    private CrosswindRiskStatus mapCrosswindStatus(CrosswindResult result) {
        if (result.isUncertainWind()) {
            return CrosswindRiskStatus.UNCERTAIN;
        }
        switch (result.getStatus()) {
            case SAFE: return CrosswindRiskStatus.SAFE;
            case CAUTION: return CrosswindRiskStatus.CAUTION;
            case DANGEROUS: return CrosswindRiskStatus.DANGEROUS;
            default: return CrosswindRiskStatus.UNCERTAIN;
        }
    }

    private RunwaySufficiencyStatus mapRunwayStatus(RunwaySufficiencyResult result) {
        switch (result.getStatus()) {
            case SAFE:
            case CAUTION:
                return RunwaySufficiencyStatus.SUFFICIENT;
            case DANGEROUS:
                return RunwaySufficiencyStatus.INSUFFICIENT;
            default:
                return RunwaySufficiencyStatus.NOT_EVALUATED;
        }
    }
}