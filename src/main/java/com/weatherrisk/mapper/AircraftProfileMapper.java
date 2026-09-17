package com.weatherrisk.mapper;

import com.weatherrisk.dto.AircraftProfileDTO;
import com.weatherrisk.entity.AircraftProfile;
import org.springframework.stereotype.Component;

/**
 * Mapper component for converting between AircraftProfile entity and AircraftProfileDTO.
 */
@Component
public class AircraftProfileMapper {

    public AircraftProfileDTO toDTO(AircraftProfile entity) {
        if (entity == null) return null;
        return AircraftProfileDTO.builder()
                .id(entity.getId())
                .name(entity.getName())
                .maxCrosswindKt(entity.getMaxCrosswindKt())
                .minVisibilitySm(entity.getMinVisibilitySm())
                .requiredRunwayLengthFt(entity.getRequiredRunwayLengthFt())
                .build();
    }

    public AircraftProfile toEntity(AircraftProfileDTO dto) {
        if (dto == null) return null;
        return AircraftProfile.builder()
                .id(dto.getId())
                .name(dto.getName())
                .maxCrosswindKt(dto.getMaxCrosswindKt())
                .minVisibilitySm(dto.getMinVisibilitySm())
                .requiredRunwayLengthFt(dto.getRequiredRunwayLengthFt())
                .build();
    }
}
