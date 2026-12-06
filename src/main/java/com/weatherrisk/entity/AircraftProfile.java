package com.weatherrisk.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

/**
 * Performance profile for an aircraft type.
 * Defines limitations used during risk evaluations (crosswind limits, runway required).
 */
@Entity
@Table(name = "aircraft_profiles")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AircraftProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "name", nullable = false, length = 100)
    private String name;

    // Max demonstrated crosswind limit in knots (e.g. 15 for C172, 33 for B737)
    @Column(name = "max_crosswind_kt", nullable = false)
    private Integer maxCrosswindKt;

    // Minimum visibility needed in statute miles (e.g. 3.0 for VFR)
    @Column(name = "min_visibility_sm")
    private Double minVisibilitySm;

    // Base runway length needed in feet (sea level, standard temp)
    @Column(name = "required_runway_length_ft", nullable = false)
    private Double requiredRunwayLengthFt;

    // Normal cruise speed in knots (e.g. 120 for C172, 455 for B737)
    @Column(name = "cruise_speed_kt")
    private Double cruiseSpeedKt;

    // Cruise fuel flow rate in kg/hour (e.g. 32 for C172, 2450 for B737)
    @Column(name = "fuel_flow_kg_per_hour")
    private Double fuelFlowKgPerHour;

    // Typical cruise altitude in feet MSL (e.g. 8000 for C172, 36000 for B737)
    @Column(name = "cruise_altitude_ft")
    private Double cruiseAltitudeFt;

    // Standard climb rate in feet per minute
    @Column(name = "climb_rate_fpm")
    private Double climbRateFpm;

    // Standard descent rate in feet per minute
    @Column(name = "descent_rate_fpm")
    private Double descentRateFpm;

    public double getEffectiveCruiseSpeedKt() {
        if (cruiseSpeedKt != null && cruiseSpeedKt > 0) return cruiseSpeedKt;
        if (requiredRunwayLengthFt != null && requiredRunwayLengthFt > 4000) return 450.0;
        return 120.0;
    }

    public double getEffectiveFuelFlowKgPerHour() {
        if (fuelFlowKgPerHour != null && fuelFlowKgPerHour > 0) return fuelFlowKgPerHour;
        if (requiredRunwayLengthFt != null && requiredRunwayLengthFt > 4000) return 2400.0;
        return 35.0;
    }

    public double getEffectiveCruiseAltitudeFt() {
        if (cruiseAltitudeFt != null && cruiseAltitudeFt > 0) return cruiseAltitudeFt;
        if (requiredRunwayLengthFt != null && requiredRunwayLengthFt > 4000) return 34000.0;
        return 8500.0;
    }

    public double getEffectiveClimbRateFpm() {
        if (climbRateFpm != null && climbRateFpm > 0) return climbRateFpm;
        if (requiredRunwayLengthFt != null && requiredRunwayLengthFt > 4000) return 2200.0;
        return 750.0;
    }

    public double getEffectiveDescentRateFpm() {
        if (descentRateFpm != null && descentRateFpm > 0) return descentRateFpm;
        if (requiredRunwayLengthFt != null && requiredRunwayLengthFt > 4000) return 1800.0;
        return 600.0;
    }

    public boolean isJetAircraft() {
        return (requiredRunwayLengthFt != null && requiredRunwayLengthFt > 4000) ||
               (name != null && (name.contains("Boeing") || name.contains("Airbus") || name.contains("Jet")));
    }

    // Past risk evaluations run for this aircraft
    @OneToMany(mappedBy = "aircraftProfile", cascade = CascadeType.ALL)
    @Builder.Default
    private List<RiskResult> riskResults = new ArrayList<>();

    public void addRiskResult(RiskResult result) {
        if (result != null) {
            this.riskResults.add(result);
            result.setAircraftProfile(this);
        }
    }

    public void removeRiskResult(RiskResult result) {
        if (result != null) {
            this.riskResults.remove(result);
            result.setAircraftProfile(null);
        }
    }
}
