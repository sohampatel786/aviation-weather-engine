package com.weatherrisk.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

/**
 * Data transfer object for Aircraft Profile CRUD operations.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AircraftProfileDTO {

    private Long id;

    @NotBlank(message = "Aircraft name is required")
    private String name;

    @NotNull(message = "Max crosswind is required")
    private Integer maxCrosswindKt;

    private Double minVisibilitySm;

    @NotNull(message = "Required runway length is required")
    private Double requiredRunwayLengthFt;

    private Double cruiseSpeedKt;
    private Double fuelFlowKgPerHour;
    private Double cruiseAltitudeFt;
    private Double climbRateFpm;
    private Double descentRateFpm;
}
