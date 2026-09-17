package com.weatherrisk.controller;

import com.weatherrisk.dto.RiskEvaluationRequestDTO;
import com.weatherrisk.dto.RiskEvaluationResponseDTO;
import com.weatherrisk.dto.RiskResultDTO;
import com.weatherrisk.service.WeatherRiskService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * REST Controller for single-airport weather risk evaluation and historical logs.
 * Calls WeatherRiskService which orchestrates NOAA API -> Phase 1/6 Calculators -> DB Persistence.
 */
@RestController
@RequestMapping("/api/risk")
@RequiredArgsConstructor
public class WeatherRiskController {

    private final WeatherRiskService weatherRiskService;

    @PostMapping("/evaluate")
    public ResponseEntity<RiskEvaluationResponseDTO> evaluateRisk(@RequestBody RiskEvaluationRequestDTO request) {
        return ResponseEntity.ok(weatherRiskService.evaluateRisk(request));
    }

    @GetMapping("/evaluate/{icaoCode}")
    public ResponseEntity<RiskEvaluationResponseDTO> evaluateRiskGet(
            @PathVariable String icaoCode,
            @RequestParam Long aircraftId) {
        RiskEvaluationRequestDTO request = RiskEvaluationRequestDTO.builder()
                .icaoCode(icaoCode)
                .aircraftProfileId(aircraftId)
                .build();
        return ResponseEntity.ok(weatherRiskService.evaluateRisk(request));
    }

    /**
     * Phase 6: Fetch historical risk evaluations with optional ICAO filter and pagination.
     * Accessible to all users for flight history audit.
     */
    @GetMapping("/history")
    public ResponseEntity<Page<RiskResultDTO>> getEvaluationHistory(
            @RequestParam(required = false) String icao,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Pageable pageable = PageRequest.of(page, size);
        return ResponseEntity.ok(weatherRiskService.getEvaluationHistory(icao, pageable));
    }

    /**
     * Phase 6: Get a single past evaluation by ID.
     */
    @GetMapping("/history/{id}")
    public ResponseEntity<RiskResultDTO> getEvaluationById(@PathVariable Long id) {
        return ResponseEntity.ok(weatherRiskService.getEvaluationById(id));
    }
}
