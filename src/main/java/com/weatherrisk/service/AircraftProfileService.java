package com.weatherrisk.service;

import com.weatherrisk.dto.AircraftProfileDTO;
import com.weatherrisk.entity.AircraftProfile;
import com.weatherrisk.mapper.AircraftProfileMapper;
import com.weatherrisk.repository.AircraftProfileRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Service layer for AircraftProfile CRUD operations.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class AircraftProfileService {

    private final AircraftProfileRepository aircraftProfileRepository;
    private final AircraftProfileMapper aircraftProfileMapper;

    @Transactional(readOnly = true)
    public List<AircraftProfileDTO> getAllProfiles() {
        return aircraftProfileRepository.findAll().stream()
                .map(aircraftProfileMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public AircraftProfileDTO getProfileById(Long id) {
        AircraftProfile profile = aircraftProfileRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Aircraft profile not found with ID: " + id));
        return aircraftProfileMapper.toDTO(profile);
    }

    @Transactional
    public AircraftProfileDTO createProfile(AircraftProfileDTO dto) {
        if (dto == null) {
            throw new IllegalArgumentException("Aircraft profile data cannot be null");
        }
        AircraftProfile profile = aircraftProfileMapper.toEntity(dto);
        AircraftProfile saved = aircraftProfileRepository.save(profile);
        log.info("Created aircraft profile: {}", saved.getName());
        return aircraftProfileMapper.toDTO(saved);
    }

    @Transactional
    public AircraftProfileDTO updateProfile(Long id, AircraftProfileDTO dto) {
        AircraftProfile profile = aircraftProfileRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Aircraft profile not found with ID: " + id));

        profile.setName(dto.getName());
        profile.setMaxCrosswindKt(dto.getMaxCrosswindKt());
        profile.setMinVisibilitySm(dto.getMinVisibilitySm());
        profile.setRequiredRunwayLengthFt(dto.getRequiredRunwayLengthFt());

        AircraftProfile updated = aircraftProfileRepository.save(profile);
        log.info("Updated aircraft profile: {}", updated.getName());
        return aircraftProfileMapper.toDTO(updated);
    }

    @Transactional
    public void deleteProfile(Long id) {
        if (!aircraftProfileRepository.existsById(id)) {
            throw new IllegalArgumentException("Aircraft profile not found with ID: " + id);
        }
        aircraftProfileRepository.deleteById(id);
        log.info("Deleted aircraft profile with ID: {}", id);
    }
}