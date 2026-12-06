package com.weatherrisk.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Weather observation for an airport, parsed from a METAR string.
 * Holds both the raw text and decoded meteorological values.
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

    // Airport this reading belongs to
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "airport_id", nullable = false)
    private Airport airport;

    @Column(name = "timestamp", nullable = false)
    private LocalDateTime timestamp;

    // Original METAR string from NOAA
    @Column(name = "raw_metar", length = 1000, nullable = false)
    private String rawMetar;

    // Wind direction: degrees ("240"), "VRB" (variable), or "CALM"
    @Column(name = "wind_direction", length = 10)
    private String windDirection;

    // Wind speed in knots
    @Column(name = "wind_speed_kt")
    private Integer windSpeedKt;

    // Gust speed in knots (null if no gusts reported)
    @Column(name = "gust_speed_kt")
    private Integer gustSpeedKt;

    // Horizontal visibility in statute miles
    @Column(name = "visibility_sm")
    private Double visibilitySm;

    // Temperature in Celsius (can be negative)
    @Column(name = "temp_c")
    private Integer tempC;

    // Dew point in Celsius (can be negative)
    @Column(name = "dewpoint_c")
    private Integer dewpointC;

    // Altimeter setting in inches of mercury (e.g. 29.92)
    @Column(name = "altimeter_in_hg")
    private Double altimeterInHg;

    // Risk evaluations calculated against this weather reading
    @OneToMany(mappedBy = "weatherReading", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<RiskResult> riskResults = new ArrayList<>();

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
