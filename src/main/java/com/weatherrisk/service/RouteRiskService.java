package com.weatherrisk.service;

import com.weatherrisk.dto.RiskEvaluationRequestDTO;
import com.weatherrisk.dto.RiskEvaluationResponseDTO;
import com.weatherrisk.dto.RouteRiskRequestDTO;
import com.weatherrisk.dto.RouteRiskResponseDTO;
import com.weatherrisk.entity.enums.CrosswindRiskStatus;
import com.weatherrisk.entity.enums.RunwaySufficiencyStatus;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

/**
 * Service for multi-airport flight planning route risk assessment.
 * Evaluates each airport in the route sequence and aggregates an overall risk rating.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class RouteRiskService {

    private final WeatherRiskService weatherRiskService;

    @Transactional
    public RouteRiskResponseDTO evaluateRoute(RouteRiskRequestDTO request) {
        if (request == null || request.getIcaoCodes() == null || request.getIcaoCodes().isEmpty()) {
            throw new IllegalArgumentException("Route must contain at least one airport ICAO code");
        }
        if (request.getAircraftProfileId() == null) {
            throw new IllegalArgumentException("Aircraft profile ID must be provided");
        }

        List<RiskEvaluationResponseDTO> legEvaluations = new ArrayList<>();
        for (String icao : request.getIcaoCodes()) {
            RiskEvaluationRequestDTO legReq = RiskEvaluationRequestDTO.builder()
                    .icaoCode(icao.trim().toUpperCase())
                    .aircraftProfileId(request.getAircraftProfileId())
                    .build();
            legEvaluations.add(weatherRiskService.evaluateRisk(legReq));
        }

        String aircraftName = legEvaluations.isEmpty() ? "Unknown" : legEvaluations.get(0).getAircraftName();
        String overallRisk = calculateOverallRisk(legEvaluations);
        String summary = generateRouteSummary(legEvaluations, overallRisk);

        return RouteRiskResponseDTO.builder()
                .aircraftName(aircraftName)
                .legEvaluations(legEvaluations)
                .overallRiskLevel(overallRisk)
                .routeSummary(summary)
                .build();
    }

    private String calculateOverallRisk(List<RiskEvaluationResponseDTO> legs) {
        // If ANY leg is DANGEROUS or INSUFFICIENT -> overall route is DANGEROUS
        boolean hasDangerous = legs.stream().anyMatch(l ->
                l.getCrosswindStatus() == CrosswindRiskStatus.DANGEROUS ||
                l.getRunwaySufficiencyStatus() == RunwaySufficiencyStatus.INSUFFICIENT);

        if (hasDangerous) {
            return "DANGEROUS";
        }

        // If ANY leg has CAUTION or UNCERTAIN -> overall route is CAUTION
        boolean hasCaution = legs.stream().anyMatch(l ->
                l.getCrosswindStatus() == CrosswindRiskStatus.CAUTION ||
                l.getCrosswindStatus() == CrosswindRiskStatus.UNCERTAIN);

        if (hasCaution) {
            return "CAUTION";
        }

        // All legs are SAFE / SUFFICIENT
        return "SAFE";
    }

    private String generateRouteSummary(List<RiskEvaluationResponseDTO> legs, String overallRisk) {
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("Route risk evaluation for %d airport(s). Overall Route Status: %s. ",
                legs.size(), overallRisk));

        for (RiskEvaluationResponseDTO leg : legs) {
            sb.append(String.format("[%s: Crosswind %s (%.1f kt), Runway %s] ",
                    leg.getIcaoCode(),
                    leg.getCrosswindStatus(),
                    leg.getCrosswindKt() != null ? leg.getCrosswindKt() : 0.0,
                    leg.getRunwaySufficiencyStatus()));
        }

        return sb.toString().trim();
    }
}
