package com.weatherrisk.entity;

import com.weatherrisk.entity.enums.CrosswindRiskStatus;
import com.weatherrisk.entity.enums.RunwaySufficiencyStatus;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

/**
 * Stores the result of evaluating flight risk for a given weather observation and aircraft.
 * Includes crosswind analysis, runway sufficiency, and aeronautical physics metrics.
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

    // The weather reading that was evaluated
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "weather_reading_id", nullable = false)
    private WeatherReading weatherReading;

    // The aircraft profile used for the evaluation
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "aircraft_profile_id", nullable = false)
    private AircraftProfile aircraftProfile;

    // Computed crosswind component in knots
    @Column(name = "crosswind_kt")
    private Double crosswindKt;

    // SAFE, CAUTION, DANGEROUS, or UNCERTAIN
    @Enumerated(EnumType.STRING)
    @Column(name = "crosswind_status", length = 20)
    private CrosswindRiskStatus crosswindStatus;

    // SUFFICIENT, INSUFFICIENT, or NOT_EVALUATED
    @Enumerated(EnumType.STRING)
    @Column(name = "runway_sufficiency_status", length = 20)
    private RunwaySufficiencyStatus runwaySufficiencyStatus;

    // Human-readable summary of the evaluation
    @Column(name = "reasons", length = 2000)
    private String reasons;

    @Column(name = "evaluated_at", nullable = false)
    @Builder.Default
    private LocalDateTime evaluatedAt = LocalDateTime.now();

    // --- Physics Metrics ---

    // Pressure altitude: airport elevation corrected for non-standard pressure
    @Column(name = "pressure_altitude_ft")
    private Integer pressureAltitudeFt;

    // Density altitude: pressure altitude corrected for temperature
    @Column(name = "density_altitude_ft")
    private Integer densityAltitudeFt;

    // Temperature difference from standard atmosphere in °C
    @Column(name = "isa_deviation_c")
    private Double isaDeviationC;

    // Required runway length after density altitude and wind adjustments
    @Column(name = "adjusted_runway_required_ft")
    private Double adjustedRunwayRequiredFt;

    // Headwind (+) or tailwind (-) component in knots
    @Column(name = "headwind_kt")
    private Double headwindKt;

    // Drift / crab angle needed for crosswind landing (degrees)
    @Column(name = "crab_angle_deg")
    private Double crabAngleDeg;

    // True if fetched live from NOAA, false if using database fallback
    @Column(name = "live_data_used")
    private Boolean liveDataUsed;
}
