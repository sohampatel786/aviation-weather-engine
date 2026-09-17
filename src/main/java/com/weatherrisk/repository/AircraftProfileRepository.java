package com.weatherrisk.repository;

import com.weatherrisk.entity.AircraftProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Database operations for aircraft profiles.
 */
@Repository
public interface AircraftProfileRepository extends JpaRepository<AircraftProfile, Long> {

    Optional<AircraftProfile> findByName(String name);
}
