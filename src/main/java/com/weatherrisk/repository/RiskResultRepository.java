package com.weatherrisk.repository;

import com.weatherrisk.entity.RiskResult;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Spring Data JPA repository for RiskResult entity.
 * Provides custom query methods for fetching risk evaluations and history.
 */
@Repository
public interface RiskResultRepository extends JpaRepository<RiskResult, Long> {

    /**
     * Finds all risk evaluations performed for a given weather reading.
     * Returns evaluations across multiple aircraft profiles for the same observation.
     *
     * @param weatherReadingId the weather reading's primary key
     * @return list of risk results for this weather reading
     */
    List<RiskResult> findByWeatherReadingId(Long weatherReadingId);

    /**
     * Finds all risk evaluations performed for a given aircraft profile.
     * Used to track historical risk assessments for a specific aircraft across different airports/weather.
     *
     * @param aircraftProfileId the aircraft profile's primary key
     * @return list of risk results for this aircraft profile
     */
    List<RiskResult> findByAircraftProfileId(Long aircraftProfileId);

    /**
     * Finds all risk evaluations ordered by evaluation time (most recent first).
     * Supports pagination for history views.
     *
     * @param pageable pagination and sorting
     * @return page of risk results
     */
    Page<RiskResult> findAllByOrderByEvaluatedAtDesc(Pageable pageable);

    /**
     * Finds risk evaluations for a specific airport (via weather reading airport) ordered by time.
     *
     * @param icaoCode airport ICAO code
     * @param pageable pagination and sorting
     * @return page of risk results for the airport
     */
    @Query("SELECT r FROM RiskResult r WHERE r.weatherReading.airport.icaoCode = ?1 ORDER BY r.evaluatedAt DESC")
    Page<RiskResult> findByAirportIcaoCode(String icaoCode, Pageable pageable);

    /**
     * Finds risk evaluations within a date range.
     *
     * @param startDate start of range (inclusive)
     * @param endDate end of range (inclusive)
     * @param pageable pagination and sorting
     * @return page of risk results in the date range
     */
    @Query("SELECT r FROM RiskResult r WHERE r.evaluatedAt BETWEEN ?1 AND ?2 ORDER BY r.evaluatedAt DESC")
    Page<RiskResult> findByEvaluatedAtBetween(LocalDateTime startDate, LocalDateTime endDate, Pageable pageable);

    /**
     * Finds risk evaluations for a specific aircraft within a date range.
     *
     * @param aircraftProfileId aircraft profile ID
     * @param startDate start of range
     * @param endDate end of range
     * @param pageable pagination
     * @return page of risk results
     */
    @Query("SELECT r FROM RiskResult r WHERE r.aircraftProfile.id = ?1 AND r.evaluatedAt BETWEEN ?2 AND ?3 ORDER BY r.evaluatedAt DESC")
    Page<RiskResult> findByAircraftProfileIdAndEvaluatedAtBetween(Long aircraftProfileId, LocalDateTime startDate, LocalDateTime endDate, Pageable pageable);
}