package com.weatherrisk.entity;

import com.weatherrisk.entity.enums.CrosswindRiskStatus;
import com.weatherrisk.entity.enums.RunwaySufficiencyStatus;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

/**
 * RiskResult entity representing the evaluated flight risks for a specific
 * combination of WeatherReading and AircraftProfile.
 *
 * Phase 6 Enhancement: Includes full aeronautical physics metrics
 * (Pressure Altitude, Density Altitude, ISA deviation, Crab Angle, etc.)
 */
@Entity
@Table(name = "risk_results")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RiskResult {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * The weather observation that was evaluated.
     * OWNING SIDE of the WeatherReading <-> RiskResult relationship.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "weather_reading_id", nullable = false)
    private WeatherReading weatherReading;

    /**
     * The aircraft profile used for this evaluation.
     * OWNING SIDE of the AircraftProfile <-> RiskResult relationship.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "aircraft_profile_id", nullable = false)
    private AircraftProfile aircraftProfile;

    /**
     * Computed steady crosswind component in knots.
     */
    @Column(name = "crosswind_kt")
    private Double crosswindKt;

    /**
     * Evaluated crosswind risk level: SAFE, CAUTION, DANGEROUS, or UNCERTAIN (for VRB wind).
     * Stored as VARCHAR via EnumType.STRING.
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "crosswind_status", length = 20)
    private CrosswindRiskStatus crosswindStatus;

    /**
     * Evaluated runway length sufficiency: SUFFICIENT, INSUFFICIENT, or NOT_EVALUATED.
     * Stored as VARCHAR via EnumType.STRING.
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "runway_sufficiency_status", length = 20)
    private RunwaySufficiencyStatus runwaySufficiencyStatus;

    /**
     * Plain-language explanation of both evaluations (crosswind and runway).
     * Sized up to 2000 characters to store detailed reasons.
     */
    @Column(name = "reasons", length = 2000)
    private String reasons;

    /**
     * Timestamp when this risk assessment was calculated.
     */
    @Column(name = "evaluated_at", nullable = false)
    @Builder.Default
    private LocalDateTime evaluatedAt = LocalDateTime.now();

    // =========================================================================
    // PHASE 6: Aeronautical Physics Metrics
    // =========================================================================

    /**
     * Pressure Altitude in feet (calculated from airport elevation + altimeter setting).
     */
    @Column(name = "pressure_altitude_ft")
    private Integer pressureAltitudeFt;

    /**
     * Density Altitude in feet (Pressure Altitude corrected for non-standard temperature).
     * Critical for performance calculations — high DA = reduced engine/prop/wing performance.
     */
    @Column(name = "density_altitude_ft")
    private Integer densityAltitudeFt;

    /**
     * ISA Temperature Deviation in °C (OAT - ISA standard temperature at elevation).
     * Positive = hotter than standard (worse performance), Negative = colder (better performance).
     */
    @Column(name = "isa_deviation_c")
    private Double isaDeviationC;

    /**
     * Adjusted required runway length after density altitude and wind corrections (feet).
     */
    @Column(name = "adjusted_runway_required_ft")
    private Double adjustedRunwayRequiredFt;

    /**
     * Headwind component in knots (positive = headwind, negative = tailwind).
     * Used for takeoff roll adjustment.
     */
    @Column(name = "headwind_kt")
    private Double headwindKt;

    /**
     * Approach crab/drift angle in degrees (arcsin(crosswind / Vref)).
     * Indicates required nose-left/nose-right correction for crosswind landing.
     */
    @Column(name = "crab_angle_deg")
    private Double crabAngleDeg;

    /**
     * Whether live NOAA data was used (true) or historical database fallback (false).
     */
    @Column(name = "live_data_used")
    private Boolean liveDataUsed;
}