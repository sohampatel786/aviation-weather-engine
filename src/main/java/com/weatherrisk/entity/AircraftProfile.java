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
