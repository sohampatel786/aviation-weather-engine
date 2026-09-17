package com.weatherrisk.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;

/**
 * Data transfer object for Airport CRUD operations and mapping.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AirportDTO {

    private Long id;

    @NotBlank(message = "ICAO code is required")
    @Size(min = 4, max = 4, message = "ICAO code must be exactly 4 characters")
    private String icaoCode;

    @NotBlank(message = "Airport name is required")
    private String name;

    @NotNull(message = "Elevation is required")
    private Double elevationFt;

    @NotNull(message = "Runway heading is required")
    private Integer runwayHeading;

    @NotNull(message = "Runway length is required")
    private Double runwayLengthFt;

    private Double latitude;
    private Double longitude;
}
