package com.weatherrisk.dto;

import com.weatherrisk.entity.enums.CrosswindRiskStatus;
import com.weatherrisk.entity.enums.RunwaySufficiencyStatus;
import lombok.*;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RiskEvaluationResponseDTO {
    private Long id; // Evaluation result ID
    private String icaoCode;
    private String airportName;
    private String aircraftName;
    private WeatherReadingDTO weather;
    private Double crosswindKt;
    private CrosswindRiskStatus crosswindStatus;
    private RunwaySufficiencyStatus runwaySufficiencyStatus;
    private String reasons;
    private Boolean liveDataUsed;
    private LocalDateTime evaluatedAt;

    // Phase 6 Aeronautical Physics Metrics
    private Integer pressureAltitudeFt;
    private Integer densityAltitudeFt;
    private Double isaDeviationC;
    private Double adjustedRunwayRequiredFt;
    private Double headwindKt;
    private Double crabAngleDeg;
}