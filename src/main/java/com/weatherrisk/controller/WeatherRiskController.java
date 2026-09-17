package com.weatherrisk.controller;

import com.weatherrisk.dto.RiskEvaluationRequestDTO;
import com.weatherrisk.dto.RiskEvaluationResponseDTO;
import com.weatherrisk.dto.RiskResultDTO;
import com.weatherrisk.service.WeatherRiskService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * REST API for single-airport risk evaluations and historical flight logs.
 */
@RestController
@RequestMapping("/api/risk")
@RequiredArgsConstructor
public class WeatherRiskController {

    private final WeatherRiskService weatherRiskService;

    // POST /api/risk/evaluate — Evaluate risk for an airport + aircraft profile
    @PostMapping("/evaluate")
    public ResponseEntity<RiskEvaluationResponseDTO> evaluateRisk(@Valid @RequestBody RiskEvaluationRequestDTO request) {
        return ResponseEntity.ok(weatherRiskService.evaluateRisk(request));
    }

    // GET /api/risk/evaluate/{icao}?aircraftId={id} — Alternative GET endpoint
    @GetMapping("/evaluate/{icao}")
    public ResponseEntity<RiskEvaluationResponseDTO> evaluateRiskGet(
            @PathVariable String icao,
            @RequestParam Long aircraftId
    ) {
        RiskEvaluationRequestDTO request = RiskEvaluationRequestDTO.builder()
                .icaoCode(icao)
                .aircraftProfileId(aircraftId)
                .build();
        return ResponseEntity.ok(weatherRiskService.evaluateRisk(request));
    }

    // GET /api/risk/history?icao={icao}&page={page}&size={size} — Paginated evaluation history
    @GetMapping("/history")
    public ResponseEntity<Page<RiskResultDTO>> getHistory(
            @RequestParam(required = false) String icao,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("evaluatedAt").descending());
        return ResponseEntity.ok(weatherRiskService.getEvaluationHistory(icao, pageable));
    }

    // GET /api/risk/history/{id} — Single evaluation details by ID
    @GetMapping("/history/{id}")
    public ResponseEntity<RiskResultDTO> getEvaluationById(@PathVariable Long id) {
        return ResponseEntity.ok(weatherRiskService.getEvaluationById(id));
    }
}
