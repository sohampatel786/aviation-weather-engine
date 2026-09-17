package com.weatherrisk.dto;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RiskEvaluationRequestDTO {
    private String icaoCode;
    private Long aircraftProfileId;
}