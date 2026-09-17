package com.weatherrisk.dto;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AircraftProfileDTO {
    private Long id;
    private String name;
    private Integer maxCrosswindKt;
    private Double minVisibilitySm;
    private Double requiredRunwayLengthFt;
}