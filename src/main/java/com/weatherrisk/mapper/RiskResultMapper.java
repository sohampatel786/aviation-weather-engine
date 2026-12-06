package com.weatherrisk.mapper;

import com.weatherrisk.dto.RiskResultDTO;
import com.weatherrisk.entity.RiskResult;
import org.springframework.stereotype.Component;

/**
 * Converts between RiskResult entity (database) and RiskResultDTO (API).
 */
@Component
public class RiskResultMapper {

    public RiskResultDTO toDTO(RiskResult entity) {
        if (entity == null) return null;

        String icao = null;
        String airportName = null;
        if (entity.getWeatherReading() != null && entity.getWeatherReading().getAirport() != null) {
            icao = entity.getWeatherReading().getAirport().getIcaoCode();
            airportName = entity.getWeatherReading().getAirport().getName();
        }

        String aircraftName = entity.getAircraftProfile() != null ? entity.getAircraftProfile().getName() : null;

        return RiskResultDTO.builder()
                .id(entity.getId())
                .icaoCode(icao)
                .airportName(airportName)
                .aircraftName(aircraftName)
                .crosswindKt(entity.getCrosswindKt())
                .crosswindStatus(entity.getCrosswindStatus())
                .runwaySufficiencyStatus(entity.getRunwaySufficiencyStatus())
                .reasons(entity.getReasons())
                .evaluatedAt(entity.getEvaluatedAt())
                .liveDataUsed(entity.getLiveDataUsed())
                .pressureAltitudeFt(entity.getPressureAltitudeFt())
                .densityAltitudeFt(entity.getDensityAltitudeFt())
                .isaDeviationC(entity.getIsaDeviationC())
                .adjustedRunwayRequiredFt(entity.getAdjustedRunwayRequiredFt())
                .headwindKt(entity.getHeadwindKt())
                .crabAngleDeg(entity.getCrabAngleDeg())
                .build();
    }
}
