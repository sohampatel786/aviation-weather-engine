package com.weatherrisk.service;

import com.weatherrisk.dto.AirportDTO;
import com.weatherrisk.entity.Airport;
import com.weatherrisk.mapper.AirportMapper;
import com.weatherrisk.repository.AirportRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Service layer for Airport CRUD operations.
 * Handles DTO-to-Entity mapping, validation, and transaction boundaries.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class AirportService {

    private final AirportRepository airportRepository;
    private final AirportMapper airportMapper;

    @Transactional(readOnly = true)
    public List<AirportDTO> getAllAirports() {
        return airportRepository.findAll().stream()
                .map(airportMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public AirportDTO getAirportById(Long id) {
        Airport airport = airportRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Airport not found with ID: " + id));
        return airportMapper.toDTO(airport);
    }

    @Transactional(readOnly = true)
    public AirportDTO getAirportByIcaoCode(String icaoCode) {
        if (icaoCode == null || icaoCode.trim().isEmpty()) {
            throw new IllegalArgumentException("ICAO code cannot be null or empty");
        }
        String normalizedIcao = icaoCode.trim().toUpperCase();
        Airport airport = airportRepository.findByIcaoCode(normalizedIcao)
                .orElseThrow(() -> new IllegalArgumentException("Airport not found with ICAO code: " + normalizedIcao));
        return airportMapper.toDTO(airport);
    }

    @Transactional
    public AirportDTO createAirport(AirportDTO dto) {
        if (dto == null) {
            throw new IllegalArgumentException("Airport data cannot be null");
        }
        String normalizedIcao = dto.getIcaoCode().trim().toUpperCase();
        if (airportRepository.existsByIcaoCode(normalizedIcao)) {
            throw new IllegalArgumentException("Airport with ICAO code " + normalizedIcao + " already exists");
        }
        dto.setIcaoCode(normalizedIcao);
        Airport airport = airportMapper.toEntity(dto);
        Airport saved = airportRepository.save(airport);
        log.info("Created airport: {} ({})", saved.getIcaoCode(), saved.getName());
        return airportMapper.toDTO(saved);
    }

    @Transactional
    public AirportDTO updateAirport(Long id, AirportDTO dto) {
        Airport airport = airportRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Airport not found with ID: " + id));

        airport.setName(dto.getName());
        airport.setElevationFt(dto.getElevationFt());
        airport.setRunwayHeading(dto.getRunwayHeading());
        airport.setRunwayLengthFt(dto.getRunwayLengthFt());

        Airport updated = airportRepository.save(airport);
        log.info("Updated airport: {} ({})", updated.getIcaoCode(), updated.getName());
        return airportMapper.toDTO(updated);
    }

    @Transactional
    public void deleteAirport(Long id) {
        if (!airportRepository.existsById(id)) {
            throw new IllegalArgumentException("Airport not found with ID: " + id);
        }
        airportRepository.deleteById(id);
        log.info("Deleted airport with ID: {}", id);
    }
}