package com.weatherrisk.dto;

import com.weatherrisk.entity.enums.CrosswindRiskStatus;
import com.weatherrisk.entity.enums.RunwaySufficiencyStatus;
import lombok.*;

import java.time.LocalDateTime;

/**
 * Response returned after evaluating risk for a single airport.
 * Contains decoded weather, crosswind analysis, runway sufficiency, and physics metrics.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RiskEvaluationResponseDTO {

    private Long id;
    private String icaoCode;
    private String airportName;
    private String aircraftName;
    private WeatherReadingDTO weather;

    // Crosswind analysis
    private Double crosswindKt;
    private CrosswindRiskStatus crosswindStatus;

    // Runway analysis
    private RunwaySufficiencyStatus runwaySufficiencyStatus;

    // Summary & metadata
    private String reasons;
    private Boolean liveDataUsed;
    private LocalDateTime evaluatedAt;

    // Aeronautical Physics Metrics
    private Integer pressureAltitudeFt;
    private Integer densityAltitudeFt;
    private Double isaDeviationC;
    private Double adjustedRunwayRequiredFt;
    private Double headwindKt;
    private Double crabAngleDeg;
}
