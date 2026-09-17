package com.weatherrisk.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * WeatherReading entity representing a METAR observation recorded for an airport.
 * Holds both the raw observation string and all parsed meteorological parameters.
 *
 * =========================================================================
 * ARCHITECTURAL COMMENTARY: OWNING SIDE OF RELATIONSHIP
 * =========================================================================
 *
 * Relationship: WeatherReading (N) =====> (1) Airport
 *
 * 1. WHY IS WeatherReading THE OWNING SIDE?
 *    - WeatherReading declares `@JoinColumn(name = "airport_id", nullable = false)`.
 *    - The physical MySQL table `weather_readings` contains the `airport_id` BIGINT foreign key column.
 *    - Hibernate manages the persistence and foreign key assignment based on this field.
 *      When you call `weatherReading.setAirport(airport)`, Hibernate generates:
 *      `INSERT INTO weather_readings (airport_id, ...) VALUES (1, ...)`
 *
 * 2. LAZY FETCHING STRATEGY (FetchType.LAZY):
 *    - By default, @ManyToOne uses FetchType.EAGER in JPA, which triggers an automatic
 *      JOIN or secondary SELECT for the Airport entity whenever a WeatherReading is loaded.
 *    - Setting `fetch = FetchType.LAZY` prevents loading the full Airport entity into memory
 *      when querying large lists of weather history, preventing the classic "N+1 SELECT" problem.
 *
 * 3. RELATIONSHIP TO RiskResult:
 *    - WeatherReading is also the 1 side in: WeatherReading (1) <=====> (N) RiskResult.
 *    - One weather observation can be evaluated against multiple different aircraft profiles
 *      (e.g., evaluating today's weather at KATL for a Cessna 172, a Piper Archer, and a Boeing 737).
 * =========================================================================
 */
@Entity
@Table(name = "weather_readings")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class WeatherReading {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * The airport this weather observation belongs to.
     * OWNING SIDE of the Airport <-> WeatherReading relationship.
     * Holds the physical foreign key column "airport_id" in MySQL.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "airport_id", nullable = false)
    private Airport airport;

    /**
     * Observation timestamp (converted to LocalDateTime).
     */
    @Column(name = "timestamp", nullable = false)
    private LocalDateTime timestamp;

    /**
     * Original raw METAR string (up to 1000 characters).
     * Kept for audit trail, debugging, and re-parsing.
     */
    @Column(name = "raw_metar", length = 1000, nullable = false)
    private String rawMetar;

    /**
     * Wind direction: can be degrees ("240", "360") or "VRB" for variable wind, or "CALM".
     * Stored as String to explicitly support "VRB" and "CALM" without sentinel integer values.
     */
    @Column(name = "wind_direction", length = 10)
    private String windDirection;

    /**
     * Steady wind speed in knots.
     */
    @Column(name = "wind_speed_kt")
    private Integer windSpeedKt;

    /**
     * Wind gust in knots. Nullable (null if no gust was reported in METAR).
     */
    @Column(name = "gust_speed_kt")
    private Integer gustSpeedKt;

    /**
     * Visibility in statute miles. Nullable (e.g., 10.0, 0.5, 1.5).
     */
    @Column(name = "visibility_sm")
    private Double visibilitySm;

    /**
     * Temperature in degrees Celsius. Negative values supported.
     */
    @Column(name = "temp_c")
    private Integer tempC;

    /**
     * Dew point in degrees Celsius. Negative values supported.
     */
    @Column(name = "dewpoint_c")
    private Integer dewpointC;

    /**
     * Altimeter setting in inches of mercury (e.g., 30.09 from "A3009").
     */
    @Column(name = "altimeter_in_hg")
    private Double altimeterInHg;

    /**
     * Risk evaluations computed for this weather reading against various aircraft profiles.
     * One weather reading can have multiple evaluations.
     */
    @OneToMany(mappedBy = "weatherReading", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<RiskResult> riskResults = new ArrayList<>();

    // =========================================================================
    // Bidirectional Helper Methods (RiskResult association)
    // =========================================================================

    public void addRiskResult(RiskResult result) {
        if (result != null) {
            this.riskResults.add(result);
            result.setWeatherReading(this);
        }
    }

    public void removeRiskResult(RiskResult result) {
        if (result != null) {
            this.riskResults.remove(result);
            result.setWeatherReading(null);
        }
    }
}
