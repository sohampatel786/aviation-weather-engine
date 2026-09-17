package com.weatherrisk.mapper;

import com.weatherrisk.dto.AirportDTO;
import com.weatherrisk.entity.Airport;
import org.springframework.stereotype.Component;

/**
 * Mapper component for converting between Airport entity and AirportDTO.
 * Decouples API contract from persistence schema.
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
                .build();
    }
}
