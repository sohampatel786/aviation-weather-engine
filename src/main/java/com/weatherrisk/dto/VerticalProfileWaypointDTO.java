package com.weatherrisk.dto;

import lombok.*;

/**
 * Represents a single altitude/distance waypoint along the vertical flight profile.
 * Used to render vertical flight cross-sections, terrain clearances, freezing levels, and step climbs/descents.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class VerticalProfileWaypointDTO {

    private String label;                     // e.g. "VIDP (DEP)", "TOC (FL360)", "ENROUTE", "TOD", "VABB (ARR)"
    private String icaoCode;                  // Airport ICAO or waypoint identifier
    private double cumulativeDistanceNm;      // Distance from route origin in NM
    private double altitudeFt;                // Aircraft altitude in feet MSL
    private double terrainElevationFt;        // Ground terrain elevation in feet MSL
    private double freezingLevelFt;           // 0°C isotherm altitude in feet MSL
    private double outsideAirTempC;           // Ambient temperature at altitude
    private String flightPhase;               // "DEPARTURE", "CLIMB", "CRUISE", "DESCENT", "ARRIVAL"
    private boolean icingRisk;                // True if penetrating freezing level within cloud layers
}
