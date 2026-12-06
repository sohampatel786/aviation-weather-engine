package com.weatherrisk.dto;

import lombok.*;

/**
 * Aerodynamic, Navigation & Fuel Performance metrics for an individual flight corridor leg.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RouteLegPerformanceDTO {

    private String fromIcao;
    private String toIcao;
    private String fromAirportName;
    private String toAirportName;

    // Navigation & Track
    private double distanceNm;
    private int trueTrackDeg;
    private int trueHeadingDeg;
    private double driftAngleDeg;

    // Airspeeds & Winds Aloft
    private double calibratedAirspeedKt;
    private double trueAirspeedKt;
    private int windDirectionDeg;
    private int windSpeedKt;
    private double headwindComponentKt; // positive = headwind, negative = tailwind
    private double crosswindComponentKt;
    private double groundspeedKt;

    // Flight Time & Fuel
    private double eteMinutes;
    private String eteFormatted;        // e.g. "1h 14m"
    private double legFuelBurnKg;

    // Altitudes & Atmospheric Conditions
    private double cruiseAltitudeFt;
    private int freezingLevelFt;
    private double topOfClimbDistanceNm;
    private double topOfDescentDistanceNm;
    private double fromElevationFt;
    private double toElevationFt;
    private String icingRiskLevel;       // "NONE", "LIGHT", "MODERATE", "SEVERE"
}
