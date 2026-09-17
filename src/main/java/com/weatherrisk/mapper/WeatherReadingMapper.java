package com.weatherrisk.mapper;

import com.weatherrisk.dto.WeatherReadingDTO;
import com.weatherrisk.entity.WeatherReading;
import org.springframework.stereotype.Component;

/**
 * Mapper component for converting WeatherReading entity to WeatherReadingDTO.
 */
@Component
public class WeatherReadingMapper {

    public WeatherReadingDTO toDTO(WeatherReading entity) {
        if (entity == null) return null;
        return WeatherReadingDTO.builder()
                .id(entity.getId())
                .airportIcaoCode(entity.getAirport() != null ? entity.getAirport().getIcaoCode() : null)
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
