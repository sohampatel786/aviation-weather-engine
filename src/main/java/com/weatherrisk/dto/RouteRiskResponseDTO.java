package com.weatherrisk.dto;

import lombok.*;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RouteRiskResponseDTO {
    private String aircraftName;
    private List<RiskEvaluationResponseDTO> legEvaluations;
    private String overallRiskLevel; // "SAFE", "CAUTION", "DANGEROUS"
    private String routeSummary;
}