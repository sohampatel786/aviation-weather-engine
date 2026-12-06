package com.weatherrisk.controller;

import com.weatherrisk.dto.RouteRiskRequestDTO;
import com.weatherrisk.dto.RouteRiskResponseDTO;
import com.weatherrisk.service.RouteRiskService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST API for multi-leg flight route risk evaluation.
 */
@RestController
@RequestMapping("/api/route")
@RequiredArgsConstructor
public class RouteRiskController {

    private final RouteRiskService routeRiskService;

    // POST /api/route/evaluate — Evaluate risk across a list of airport waypoints
    @PostMapping("/evaluate")
    public ResponseEntity<RouteRiskResponseDTO> evaluateRoute(@Valid @RequestBody RouteRiskRequestDTO request) {
        return ResponseEntity.ok(routeRiskService.evaluateRoute(request));
    }
}
