package com.weatherrisk.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

/**
 * Airport entity representing a physical airport facility.
 * Contains geometric and elevation data required for crosswind and runway calculations.
 *
 * =========================================================================
 * ARCHITECTURAL COMMENTARY: BIDIRECTIONAL ONE-TO-MANY MAPPING
 * =========================================================================
 *
 * Relationship: Airport (1) <=====> (N) WeatherReading
 *
 * 1. WHICH SIDE OWNS THE RELATIONSHIP?
 *    - In relational database design, a 1:N relationship is physically represented
 *      by a FOREIGN KEY column placed on the child table (weather_readings.airport_id).
 *    - The entity mapped to the table containing the foreign key is the OWNING SIDE.
 *      Therefore, WeatherReading is the OWNING SIDE, and Airport is the INVERSE
 *      (non-owning / referenced) side.
 *
 * 2. WHY USE mappedBy = "airport"?
 *    - The `mappedBy = "airport"` attribute on Airport informs Hibernate that the
 *      airports table does NOT contain an airport_id column.
 *    - It instructs Hibernate to look at the `airport` field inside the WeatherReading
 *      class to find the @JoinColumn and determine how to manage the foreign key.
 *    - Without mappedBy, Hibernate would create an unwanted join table (airport_weather_readings).
 *
 * 3. CASCADE & ORPHAN REMOVAL:
 *    - cascade = CascadeType.ALL: Operations (PERSIST, MERGE, REMOVE) on Airport
 *      automatically cascade to its associated WeatherReadings.
 *    - orphanRemoval = true: If a WeatherReading is removed from this list, Hibernate
 *      automatically executes a DELETE query to remove it from the database, preventing
 *      orphaned rows with null foreign keys.
 *
 * 4. SYNCHRONIZATION HELPER METHODS:
 *    - addWeatherReading() and removeWeatherReading() maintain both sides of the
 *      bidirectional association in Java memory before persisting, avoiding subtle
 *      in-memory state bugs.
 * =========================================================================
 */
@Entity
@Table(name = "airports")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Airport {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 4-letter ICAO airport code (e.g., "KJFK", "KATL", "KORD").
     * Must be unique and non-null.
     */
    @Column(name = "icao_code", unique = true, nullable = false, length = 4)
    private String icaoCode;

    /**
     * Human-readable airport name (e.g., "Hartsfield-Jackson Atlanta International").
     */
    @Column(name = "name", nullable = false, length = 150)
    private String name;

    /**
     * Airport elevation in feet above mean sea level (MSL).
     * Used for density altitude calculations in Phase 3+.
     */
    @Column(name = "elevation_ft")
    private Double elevationFt;

    /**
     * Primary runway magnetic heading in degrees (0 to 360).
     * Example: 180 for Runway 18, 90 for Runway 09, 360 for Runway 36.
     */
    @Column(name = "runway_heading")
    private Integer runwayHeading;

    /**
     * Available runway length in feet.
     */
    @Column(name = "runway_length_ft")
    private Double runwayLengthFt;

    /**
     * Historical weather readings recorded for this airport.
     * Inverse (non-owning) side of the bidirectional relationship.
     */
    @OneToMany(mappedBy = "airport", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<WeatherReading> weatherReadings = new ArrayList<>();

    // =========================================================================
    // Bidirectional Helper Methods (Synchronization)
    // =========================================================================

    /**
     * Adds a WeatherReading to this airport and synchronizes the child's reference.
     * Ensures both sides of the relationship are in sync in Java heap memory.
     *
     * @param reading the weather reading to add
     */
    public void addWeatherReading(WeatherReading reading) {
        if (reading != null) {
            this.weatherReadings.add(reading);
            reading.setAirport(this);
        }
    }

    /**
     * Removes a WeatherReading from this airport and clears the child's reference.
     * With orphanRemoval = true, this triggers a database DELETE for the reading.
     *
     * @param reading the weather reading to remove
     */
    public void removeWeatherReading(WeatherReading reading) {
        if (reading != null) {
            this.weatherReadings.remove(reading);
            reading.setAirport(null);
        }
    }
}
