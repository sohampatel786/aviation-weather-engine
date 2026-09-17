package com.weatherrisk.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

/**
 * AircraftProfile entity representing an aircraft make and model's performance limitations.
 * Used to evaluate crosswind and runway sufficiency risks for a flight.
 *
 * Table: aircraft_profiles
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

    /**
     * Aircraft profile name (e.g., "Cessna 172 Skyhawk", "Piper PA-28-181 Archer", "Boeing 737-800").
     */
    @Column(name = "name", nullable = false, length = 100)
    private String name;

    /**
     * Maximum demonstrated crosswind limit in knots.
     * Example: 15 kt for Cessna 172, 17 kt for Piper Archer, 33 kt for Boeing 737.
     */
    @Column(name = "max_crosswind_kt", nullable = false)
    private Integer maxCrosswindKt;

    /**
     * Minimum required visibility in statute miles for VFR flight (e.g., 3.0 SM).
     */
    @Column(name = "min_visibility_sm")
    private Double minVisibilitySm;

    /**
     * Baseline required takeoff/landing runway length in feet (sea level, standard temperature).
     * Used as baseline for density altitude adjustments in Phase 3+.
     */
    @Column(name = "required_runway_length_ft", nullable = false)
    private Double requiredRunwayLengthFt;

    /**
     * Risk evaluations performed against this aircraft profile.
     * Inverse side of the AircraftProfile <-> RiskResult relationship.
     */
    @OneToMany(mappedBy = "aircraftProfile", cascade = CascadeType.ALL)
    @Builder.Default
    private List<RiskResult> riskResults = new ArrayList<>();

    // =========================================================================
    // Bidirectional Helper Methods
    // =========================================================================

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
