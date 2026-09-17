package com.weatherrisk.dto;

import lombok.*;

import java.time.LocalDateTime;

/**
 * Data transfer object for weather observations returned by the API.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class WeatherReadingDTO {

    private Long id;
    private String icaoCode;
    private String airportName;
    private LocalDateTime timestamp;
    private String rawMetar;
    private String windDirection;
    private Integer windSpeedKt;
    private Integer gustSpeedKt;
    private Double visibilitySm;
    private Integer tempC;
    private Integer dewpointC;
    private Double altimeterInHg;
}
