package com.weatherrisk.repository;

import com.weatherrisk.entity.WeatherReading;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Database operations for METAR weather observations.
 */
@Repository
public interface WeatherReadingRepository extends JpaRepository<WeatherReading, Long> {

    // Get all weather readings for an airport, newest first
    List<WeatherReading> findByAirportIcaoCodeOrderByTimestampDesc(String icaoCode);

    // Get the most recent weather reading for an airport (fallback when live NOAA API is down)
    Optional<WeatherReading> findTopByAirportIcaoCodeOrderByTimestampDesc(String icaoCode);
}
