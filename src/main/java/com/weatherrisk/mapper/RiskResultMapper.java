package com.weatherrisk.mapper;

import com.weatherrisk.dto.RiskResultDTO;
import com.weatherrisk.entity.RiskResult;
import org.springframework.stereotype.Component;

/**
 * Mapper component for converting RiskResult entity to RiskResultDTO.
 */
@Component
public class RiskResultMapper {

    public RiskResultDTO toDTO(RiskResult entity) {
        if (entity == null) return null;

        String airportIcao = null;
        String airportName = null;
        if (entity.getWeatherReading() != null && entity.getWeatherReading().getAirport() != null) {
            airportIcao = entity.getWeatherReading().getAirport().getIcaoCode();
            airportName = entity.getWeatherReading().getAirport().getName();
        }

        return RiskResultDTO.builder()
                .id(entity.getId())
                .weatherReadingId(entity.getWeatherReading() != null ? entity.getWeatherReading().getId() : null)
                .aircraftProfileId(entity.getAircraftProfile() != null ? entity.getAircraftProfile().getId() : null)
                .aircraftName(entity.getAircraftProfile() != null ? entity.getAircraftProfile().getName() : null)
                .airportIcao(airportIcao)
                .airportName(airportName)
                .crosswindKt(entity.getCrosswindKt())
                .crosswindStatus(entity.getCrosswindStatus())
                .runwaySufficiencyStatus(entity.getRunwaySufficiencyStatus())
                .reasons(entity.getReasons())
                .evaluatedAt(entity.getEvaluatedAt())
                .pressureAltitudeFt(entity.getPressureAltitudeFt())
                .densityAltitudeFt(entity.getDensityAltitudeFt())
                .isaDeviationC(entity.getIsaDeviationC())
                .adjustedRunwayRequiredFt(entity.getAdjustedRunwayRequiredFt())
                .headwindKt(entity.getHeadwindKt())
                .crabAngleDeg(entity.getCrabAngleDeg())
                .liveDataUsed(entity.getLiveDataUsed())
                .build();
    }
}
