package com.weatherrisk.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

/**
 * Request body for evaluating risk at a single airport.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RiskEvaluationRequestDTO {

    @NotBlank(message = "ICAO code is required")
    private String icaoCode;

    @NotNull(message = "Aircraft profile ID is required")
    private Long aircraftProfileId;
}
