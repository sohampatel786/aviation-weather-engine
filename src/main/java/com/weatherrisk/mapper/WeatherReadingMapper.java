package com.weatherrisk.mapper;

import com.weatherrisk.dto.WeatherReadingDTO;
import com.weatherrisk.entity.WeatherReading;
import org.springframework.stereotype.Component;

/**
 * Converts between WeatherReading entity (database) and WeatherReadingDTO (API).
 */
@Component
public class WeatherReadingMapper {

    public WeatherReadingDTO toDTO(WeatherReading entity) {
        if (entity == null) return null;

        return WeatherReadingDTO.builder()
                .id(entity.getId())
                .icaoCode(entity.getAirport() != null ? entity.getAirport().getIcaoCode() : null)
                .airportName(entity.getAirport() != null ? entity.getAirport().getName() : null)
                .timestamp(entity.getTimestamp())
                .rawMetar(entity.getRawMetar())
                .windDirection(entity.getWindDirection())
                .windSpeedKt(entity.getWindSpeedKt())
                .gustSpeedKt(entity.getGustSpeedKt())
                .visibilitySm(entity.getVisibilitySm())
                .tempC(entity.getTempC())
                .dewpointC(entity.getDewpointC())
                .altimeterInHg(entity.getAltimeterInHg())
                .build();
    }
}
