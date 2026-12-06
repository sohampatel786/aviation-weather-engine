package com.weatherrisk.controller;

import com.weatherrisk.dto.DiversionAlternateDTO;
import com.weatherrisk.service.DiversionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST API for Emergency Diversion Alternate Airport Recommendations.
 */
@RestController
@RequestMapping("/api/diversion")
@RequiredArgsConstructor
public class DiversionController {

    private final DiversionService diversionService;

    // GET /api/diversion/{icao}?aircraftId={id}&radius={radiusNm}
    @GetMapping("/{icao}")
    public ResponseEntity<List<DiversionAlternateDTO>> getAlternates(
            @PathVariable String icao,
            @RequestParam Long aircraftId,
            @RequestParam(defaultValue = "350.0") Double radius
    ) {
        return ResponseEntity.ok(diversionService.findAlternates(icao, aircraftId, radius));
    }
}
