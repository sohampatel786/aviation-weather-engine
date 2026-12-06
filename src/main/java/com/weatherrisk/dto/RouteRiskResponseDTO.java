package com.weatherrisk.dto;

import lombok.*;

import java.util.List;

/**
 * Response containing evaluations for every leg of a flight route, plus an overall risk assessment.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RouteRiskResponseDTO {

    private String aircraftName;

    // Per-airport evaluations
    private List<RiskEvaluationResponseDTO> legEvaluations;

    // SAFE, CAUTION, or DANGEROUS across the whole route
    private String overallRiskLevel;

    // Plain-English summary of the route conditions
    private String routeSummary;

    // Aerodynamic performance, winds aloft, fuel burn, and vertical profile
    private RoutePerformanceDTO performance;
}
