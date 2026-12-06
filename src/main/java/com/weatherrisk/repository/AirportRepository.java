package com.weatherrisk.repository;

import com.weatherrisk.entity.Airport;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Database operations for airports.
 */
@Repository
public interface AirportRepository extends JpaRepository<Airport, Long> {

    Optional<Airport> findByIcaoCode(String icaoCode);

    boolean existsByIcaoCode(String icaoCode);
}
