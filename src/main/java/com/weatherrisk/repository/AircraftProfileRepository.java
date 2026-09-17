package com.weatherrisk.repository;

import com.weatherrisk.entity.AircraftProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Spring Data JPA repository for AircraftProfile entity.
 * Provides custom finder methods for aircraft profile lookups.
 */
@Repository
public interface AircraftProfileRepository extends JpaRepository<AircraftProfile, Long> {

    /**
     * Finds an aircraft profile by its name (e.g., "Cessna 172 Skyhawk").
     * Case-sensitive exact match.
     */
    Optional<AircraftProfile> findByName(String name);
}