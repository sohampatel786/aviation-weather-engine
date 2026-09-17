package com.weatherrisk.repository;

import com.weatherrisk.entity.WeatherReading;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Spring Data JPA repository for WeatherReading entity.
 * Provides custom query methods for fetching historical weather observations.
 */
@Repository
public interface WeatherReadingRepository extends JpaRepository<WeatherReading, Long> {

    /**
     * Finds all weather readings for a given airport, ordered from newest to oldest.
     * Used for displaying historical weather trends for an airport.
     *
     * @param airportId the airport's primary key
     * @return list of weather readings sorted by timestamp descending
     */
    List<WeatherReading> findByAirportIdOrderByTimestampDesc(Long airportId);

    /**
     * Finds the single most recent weather reading for a given airport ICAO code.
     * Used to fetch the "current" weather observation for risk evaluation.
     *
     * Derived query method translation:
     * - findTop: LIMIT 1
     * - ByAirportIcaoCode: JOIN airports WHERE icao_code = ?
     * - OrderByTimestampDesc: ORDER BY timestamp DESC
     *
     * @param icaoCode the 4-letter ICAO code
     * @return the most recent weather reading, or empty if none exist
     */
    Optional<WeatherReading> findTopByAirportIcaoCodeOrderByTimestampDesc(String icaoCode);
}