package com.weatherrisk.dto;

import com.weatherrisk.entity.enums.CrosswindRiskStatus;
import com.weatherrisk.entity.enums.RunwaySufficiencyStatus;
import lombok.*;

/**
 * DTO representing an emergency alternate airport candidate.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DiversionAlternateDTO {

    private String icaoCode;
    private String airportName;
    private Double latitude;
    private Double longitude;

    // Distance and flight track to alternate
    private Double distanceNm;
    private Integer initialBearingDeg;

    // Runway details
    private Integer runwayHeading;
    private Double runwayLengthFt;
    private Double availableMarginFt;

    // Live weather & crosswind evaluation at alternate
    private Double crosswindKt;
    private CrosswindRiskStatus crosswindStatus;
    private RunwaySufficiencyStatus runwaySufficiencyStatus;
    private Boolean isSuitable;
    private String rationale;
}
