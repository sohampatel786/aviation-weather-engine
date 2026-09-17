package com.weatherrisk.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents an airport with its runway geometry and elevation.
 * Used to calculate crosswinds and check if runways are long enough for a given aircraft.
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
