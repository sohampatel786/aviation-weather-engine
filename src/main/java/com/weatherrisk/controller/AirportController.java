package com.weatherrisk.controller;

import com.weatherrisk.dto.AirportDTO;
import com.weatherrisk.service.AirportService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST API for airport management.
 * Public reads, Admin-only writes.
 */
@RestController
@RequestMapping("/api/airports")
@RequiredArgsConstructor
public class AirportController {

    private final AirportService airportService;

    // GET /api/airports — Public
    @GetMapping
    public ResponseEntity<List<AirportDTO>> getAllAirports() {
        return ResponseEntity.ok(airportService.getAllAirports());
    }

    // GET /api/airports/{id} — Public
    @GetMapping("/{id}")
    public ResponseEntity<AirportDTO> getAirportById(@PathVariable Long id) {
        return ResponseEntity.ok(airportService.getAirportById(id));
    }

    // GET /api/airports/icao/{icao} — Public
    @GetMapping("/icao/{icao}")
    public ResponseEntity<AirportDTO> getAirportByIcao(@PathVariable String icao) {
        return ResponseEntity.ok(airportService.getAirportByIcaoCode(icao));
    }

    // POST /api/airports — Admin only
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<AirportDTO> createAirport(@Valid @RequestBody AirportDTO dto) {
        AirportDTO created = airportService.createAirport(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    // PUT /api/airports/{id} — Admin only
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<AirportDTO> updateAirport(@PathVariable Long id, @Valid @RequestBody AirportDTO dto) {
        return ResponseEntity.ok(airportService.updateAirport(id, dto));
    }

    // DELETE /api/airports/{id} — Admin only
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteAirport(@PathVariable Long id) {
        airportService.deleteAirport(id);
        return ResponseEntity.noContent().build();
    }
}
