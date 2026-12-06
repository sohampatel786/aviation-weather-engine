package com.weatherrisk.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents an airport with runway geometry, elevation, and geographical coordinates.
 * Used for crosswind calculations, runway sufficiency checks, and geospatial mapping.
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

    // 4-letter ICAO code (e.g. VIDP for Delhi, KATL for Atlanta)
    @Column(name = "icao_code", unique = true, nullable = false, length = 4)
    private String icaoCode;

    @Column(name = "name", nullable = false, length = 150)
    private String name;

    // Elevation in feet above sea level (used for density altitude)
    @Column(name = "elevation_ft")
    private Double elevationFt;

    // Primary runway heading in magnetic degrees (e.g. 90 for Runway 09, 270 for Runway 27)
    @Column(name = "runway_heading")
    private Integer runwayHeading;

    // Available runway length in feet
    @Column(name = "runway_length_ft")
    private Double runwayLengthFt;

    // Geographic latitude in decimal degrees (e.g. 28.5562 for Delhi VIDP)
    @Column(name = "latitude")
    private Double latitude;

    // Geographic longitude in decimal degrees (e.g. 77.1000 for Delhi VIDP)
    @Column(name = "longitude")
    private Double longitude;

    // All weather readings recorded for this airport
    @OneToMany(mappedBy = "airport", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<WeatherReading> weatherReadings = new ArrayList<>();

    // Helper methods to keep both sides of the relationship in sync
    public void addWeatherReading(WeatherReading reading) {
        if (reading != null) {
            this.weatherReadings.add(reading);
            reading.setAirport(this);
        }
    }

    public void removeWeatherReading(WeatherReading reading) {
        if (reading != null) {
            this.weatherReadings.remove(reading);
            reading.setAirport(null);
        }
    }
}
