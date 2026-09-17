package com.weatherrisk.dto;

import com.weatherrisk.entity.enums.CrosswindRiskStatus;
import com.weatherrisk.entity.enums.RunwaySufficiencyStatus;
import lombok.*;

import java.time.LocalDateTime;

/**
 * DTO representing a historical risk evaluation record from the database.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RiskResultDTO {

    private Long id;
    private String icaoCode;
    private String airportName;
    private String aircraftName;
    private Double crosswindKt;
    private CrosswindRiskStatus crosswindStatus;
    private RunwaySufficiencyStatus runwaySufficiencyStatus;
    private String reasons;
    private LocalDateTime evaluatedAt;
    private Boolean liveDataUsed;

    // Physics metrics
    private Integer pressureAltitudeFt;
    private Integer densityAltitudeFt;
    private Double isaDeviationC;
    private Double adjustedRunwayRequiredFt;
    private Double headwindKt;
    private Double crabAngleDeg;
}
