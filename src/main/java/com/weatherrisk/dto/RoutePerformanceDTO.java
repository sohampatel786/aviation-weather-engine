package com.weatherrisk.dto;

import lombok.*;

import java.util.List;

/**
 * Aggregated Aerodynamic & Fuel Performance assessment for an entire multi-leg flight route.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RoutePerformanceDTO {

    // Total Navigation & Time
    private double totalDistanceNm;
    private double totalEteMinutes;
    private String totalFlightTimeFormatted;    // e.g. "2h 45m"
    private double averageGroundspeedKt;

    // Cruise Performance
    private double cruiseAltitudeFt;
    private double cruiseTrueAirspeedKt;

    // Fuel Breakdown (ICAO / FAA Standard)
    private double taxiFuelKg;
    private double climbFuelPenaltyKg;
    private double tripCruiseFuelKg;
    private double contingencyFuelKg;          // 5% of trip
    private double alternateReserveFuelKg;     // 45-min IFR reserve
    private double totalRampFuelRequiredKg;    // Total ramp release fuel
    private double fuelEnduranceHours;
    private String fuelEnduranceFormatted;     // e.g. "4h 30m"

    // Breakdown per leg and vertical waypoint profile
    private List<RouteLegPerformanceDTO> legPerformances;
    private List<VerticalProfileWaypointDTO> verticalProfile;
}
