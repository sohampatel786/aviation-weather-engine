package com.weatherrisk.dto;

import com.weatherrisk.entity.enums.CrosswindRiskStatus;
import com.weatherrisk.entity.enums.RunwaySufficiencyStatus;
import lombok.*;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RiskResultDTO {
    private Long id;
    private Long weatherReadingId;
    private Long aircraftProfileId;
    private String aircraftName;
    private String airportIcao;
    private String airportName;
    private Double crosswindKt;
    private CrosswindRiskStatus crosswindStatus;
    private RunwaySufficiencyStatus runwaySufficiencyStatus;
    private String reasons;
    private LocalDateTime evaluatedAt;

    // Phase 6 Aeronautical Physics Fields
    private Integer pressureAltitudeFt;
    private Integer densityAltitudeFt;
    private Double isaDeviationC;
    private Double adjustedRunwayRequiredFt;
    private Double headwindKt;
    private Double crabAngleDeg;
    private Boolean liveDataUsed;
}