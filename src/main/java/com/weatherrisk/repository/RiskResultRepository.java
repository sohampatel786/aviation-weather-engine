package com.weatherrisk.repository;

import com.weatherrisk.entity.RiskResult;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * Database operations for risk evaluation history.
 */
@Repository
public interface RiskResultRepository extends JpaRepository<RiskResult, Long> {

    // Get paginated history for all airports, newest first
    Page<RiskResult> findAllByOrderByEvaluatedAtDesc(Pageable pageable);

    // Get paginated history for a specific airport
    @Query("SELECT r FROM RiskResult r WHERE r.weatherReading.airport.icaoCode = :icaoCode ORDER BY r.evaluatedAt DESC")
    Page<RiskResult> findByAirportIcaoCode(@Param("icaoCode") String icaoCode, Pageable pageable);
}
