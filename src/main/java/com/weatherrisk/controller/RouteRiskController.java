package com.weatherrisk.controller;

import com.weatherrisk.dto.RouteRiskRequestDTO;
import com.weatherrisk.dto.RouteRiskResponseDTO;
import com.weatherrisk.service.RouteRiskService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * REST Controller for multi-airport flight planning route risk assessment.
 * Calls RouteRiskService which evaluates each leg and aggregates overall risk.
 */
@RestController
@RequestMapping("/api/route")
@RequiredArgsConstructor
public class RouteRiskController {

    private final RouteRiskService routeRiskService;

    @PostMapping("/evaluate")
    public ResponseEntity<RouteRiskResponseDTO> evaluateRoute(@RequestBody RouteRiskRequestDTO request) {
        return ResponseEntity.ok(routeRiskService.evaluateRoute(request));
    }
}