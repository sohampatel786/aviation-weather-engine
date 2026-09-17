package com.weatherrisk.repository;

import com.weatherrisk.entity.Airport;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Spring Data JPA repository for Airport entity.
 * Provides custom finder methods for ICAO code lookups.
 */
@Repository
public interface AirportRepository extends JpaRepository<Airport, Long> {

    /**
     * Finds an airport by its 4-letter ICAO code (e.g., "KJFK", "KATL").
     * Case-sensitive exact match.
     */
    Optional<Airport> findByIcaoCode(String icaoCode);

    /**
     * Checks if an ICAO code already exists.
     * Used for validation before creating new airports.
     */
    boolean existsByIcaoCode(String icaoCode);
}