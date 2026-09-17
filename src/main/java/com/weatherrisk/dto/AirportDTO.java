package com.weatherrisk.dto;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AirportDTO {
    private Long id;
    private String icaoCode;
    private String name;
    private Double elevationFt;
    private Integer runwayHeading;
    private Double runwayLengthFt;
}