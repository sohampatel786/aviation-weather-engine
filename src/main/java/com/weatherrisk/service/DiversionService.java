package com.weatherrisk.service;

import com.aviation.core.calc.GeodesicCalculator;
import com.weatherrisk.dto.DiversionAlternateDTO;
import com.weatherrisk.dto.RiskEvaluationRequestDTO;
import com.weatherrisk.dto.RiskEvaluationResponseDTO;
import com.weatherrisk.entity.AircraftProfile;
import com.weatherrisk.entity.Airport;
import com.weatherrisk.entity.enums.CrosswindRiskStatus;
import com.weatherrisk.entity.enums.RunwaySufficiencyStatus;
import com.weatherrisk.repository.AircraftProfileRepository;
import com.weatherrisk.repository.AirportRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Service for finding and ranking safe emergency diversion alternate airports.
 *
 * Algorithm:
 * 1. Find origin airport coordinates.
 * 2. Calculate Haversine geodesic distance to all registered airports.
 * 3. Filter candidates within search radius (e.g. 250 Nautical Miles).
 * 4. Run risk evaluation (live weather + crosswind + runway check) on each candidate.
 * 5. Rank candidates by safety status first (SAFE > CAUTION), then by shortest distance.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class DiversionService {

    private final AirportRepository airportRepository;
    private final AircraftProfileRepository aircraftProfileRepository;
    private final WeatherRiskService weatherRiskService;

    @Transactional
    public List<DiversionAlternateDTO> findAlternates(String icaoCode, Long aircraftProfileId, Double maxRadiusNm) {
        if (icaoCode == null || icaoCode.trim().isEmpty()) {
            throw new IllegalArgumentException("ICAO code is required");
        }
        if (aircraftProfileId == null) {
            throw new IllegalArgumentException("Aircraft profile ID is required");
        }

        double radius = (maxRadiusNm != null && maxRadiusNm > 0) ? maxRadiusNm : 350.0;
        String normalizedIcao = icaoCode.trim().toUpperCase();

        Airport origin = airportRepository.findByIcaoCode(normalizedIcao)
                .orElseThrow(() -> new IllegalArgumentException("Airport not found: " + normalizedIcao));

        AircraftProfile profile = aircraftProfileRepository.findById(aircraftProfileId)
                .orElseThrow(() -> new IllegalArgumentException("Aircraft profile not found: " + aircraftProfileId));

        if (origin.getLatitude() == null || origin.getLongitude() == null) {
            log.warn("Origin airport {} lacks latitude/longitude coordinates", normalizedIcao);
            return new ArrayList<>();
        }

        List<Airport> allAirports = airportRepository.findAll();
        List<DiversionAlternateDTO> candidates = new ArrayList<>();

        for (Airport candidate : allAirports) {
            // Skip the origin airport itself
            if (candidate.getIcaoCode().equalsIgnoreCase(origin.getIcaoCode())) continue;
            if (candidate.getLatitude() == null || candidate.getLongitude() == null) continue;

            // Compute Haversine distance
            double distanceNm = GeodesicCalculator.calculateDistanceNm(
                    origin.getLatitude(), origin.getLongitude(),
                    candidate.getLatitude(), candidate.getLongitude()
            );

            if (distanceNm <= radius) {
                int bearing = GeodesicCalculator.calculateBearing(
                        origin.getLatitude(), origin.getLongitude(),
                        candidate.getLatitude(), candidate.getLongitude()
                );

                try {
                    // Evaluate weather and runway at candidate airport
                    RiskEvaluationResponseDTO eval = weatherRiskService.evaluateRisk(
                            RiskEvaluationRequestDTO.builder()
                                    .icaoCode(candidate.getIcaoCode())
                                    .aircraftProfileId(aircraftProfileId)
                                    .build()
                    );

                    boolean isSuitable = (eval.getCrosswindStatus() == CrosswindRiskStatus.SAFE || eval.getCrosswindStatus() == CrosswindRiskStatus.CAUTION) &&
                                         (eval.getRunwaySufficiencyStatus() == RunwaySufficiencyStatus.SUFFICIENT);

                    double runwayAvail = candidate.getRunwayLengthFt() != null ? candidate.getRunwayLengthFt() : 5000.0;
                    double reqLength = eval.getAdjustedRunwayRequiredFt() != null ? eval.getAdjustedRunwayRequiredFt() : profile.getRequiredRunwayLengthFt();
                    double margin = runwayAvail - reqLength;

                    candidates.add(DiversionAlternateDTO.builder()
                            .icaoCode(candidate.getIcaoCode())
                            .airportName(candidate.getName())
                            .latitude(candidate.getLatitude())
                            .longitude(candidate.getLongitude())
                            .distanceNm(distanceNm)
                            .initialBearingDeg(bearing)
                            .runwayHeading(candidate.getRunwayHeading())
                            .runwayLengthFt(candidate.getRunwayLengthFt())
                            .availableMarginFt(Math.round(margin * 10.0) / 10.0)
                            .crosswindKt(eval.getCrosswindKt())
                            .crosswindStatus(eval.getCrosswindStatus())
                            .runwaySufficiencyStatus(eval.getRunwaySufficiencyStatus())
                            .isSuitable(isSuitable)
                            .rationale(isSuitable
                                    ? String.format("Safe alternate (%s) — %.0f NM on track %03d°. Crosswind %.1f KT, runway margin +%.0f FT.",
                                            eval.getCrosswindStatus(), distanceNm, bearing, eval.getCrosswindKt(), margin)
                                    : String.format("Caution/Unsuitable — Crosswind %s (%.1f KT), Runway %s.",
                                            eval.getCrosswindStatus(), eval.getCrosswindKt(), eval.getRunwaySufficiencyStatus()))
                            .build());

                } catch (Exception ex) {
                    log.warn("Could not evaluate diversion candidate {}: {}", candidate.getIcaoCode(), ex.getMessage());
                }
            }
        }

        // Rank candidates: Suitable first, then by distance
        return candidates.stream()
                .sorted(Comparator
                        .comparing((DiversionAlternateDTO d) -> !Boolean.TRUE.equals(d.getIsSuitable()))
                        .thenComparing(DiversionAlternateDTO::getDistanceNm))
                .limit(5)
                .collect(Collectors.toList());
    }
}
