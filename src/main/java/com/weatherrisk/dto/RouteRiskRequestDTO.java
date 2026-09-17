package com.weatherrisk.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.util.List;

/**
 * Request body for evaluating a multi-leg flight route.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RouteRiskRequestDTO {

    // List of airport ICAO codes in order of flight (e.g. ["VIDP", "VABB", "VOBL"])
    @NotEmpty(message = "Route must contain at least one airport ICAO code")
    private List<String> icaoCodes;

    @NotNull(message = "Aircraft profile ID is required")
    private Long aircraftProfileId;
}
