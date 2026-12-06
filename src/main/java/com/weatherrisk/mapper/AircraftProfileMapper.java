package com.weatherrisk.mapper;

import com.weatherrisk.dto.AircraftProfileDTO;
import com.weatherrisk.entity.AircraftProfile;
import org.springframework.stereotype.Component;

/**
 * Converts between AircraftProfile entity (database) and AircraftProfileDTO (API).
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
                .cruiseSpeedKt(entity.getCruiseSpeedKt())
                .fuelFlowKgPerHour(entity.getFuelFlowKgPerHour())
                .cruiseAltitudeFt(entity.getCruiseAltitudeFt())
                .climbRateFpm(entity.getClimbRateFpm())
                .descentRateFpm(entity.getDescentRateFpm())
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
                .cruiseSpeedKt(dto.getCruiseSpeedKt())
                .fuelFlowKgPerHour(dto.getFuelFlowKgPerHour())
                .cruiseAltitudeFt(dto.getCruiseAltitudeFt())
                .climbRateFpm(dto.getClimbRateFpm())
                .descentRateFpm(dto.getDescentRateFpm())
                .build();
    }
}
