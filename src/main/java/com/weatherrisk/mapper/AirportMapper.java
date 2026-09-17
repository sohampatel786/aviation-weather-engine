package com.weatherrisk.mapper;

import com.weatherrisk.dto.AirportDTO;
import com.weatherrisk.entity.Airport;
import org.springframework.stereotype.Component;

/**
 * Converts between Airport entity (database) and AirportDTO (API).
 */
@Component
public class AirportMapper {

    public AirportDTO toDTO(Airport entity) {
        if (entity == null) return null;

        return AirportDTO.builder()
                .id(entity.getId())
                .icaoCode(entity.getIcaoCode())
                .name(entity.getName())
                .elevationFt(entity.getElevationFt())
                .runwayHeading(entity.getRunwayHeading())
                .runwayLengthFt(entity.getRunwayLengthFt())
                .latitude(entity.getLatitude())
                .longitude(entity.getLongitude())
                .build();
    }

    public Airport toEntity(AirportDTO dto) {
        if (dto == null) return null;

        return Airport.builder()
                .id(dto.getId())
                .icaoCode(dto.getIcaoCode())
                .name(dto.getName())
                .elevationFt(dto.getElevationFt())
                .runwayHeading(dto.getRunwayHeading())
                .runwayLengthFt(dto.getRunwayLengthFt())
                .latitude(dto.getLatitude())
                .longitude(dto.getLongitude())
                .build();
    }
}
