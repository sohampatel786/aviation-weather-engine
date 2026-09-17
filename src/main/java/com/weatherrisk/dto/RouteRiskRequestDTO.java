package com.weatherrisk.dto;

import lombok.*;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RouteRiskRequestDTO {
    private List<String> icaoCodes;
    private Long aircraftProfileId;
}