package com.weatherrisk.controller;

import com.weatherrisk.dto.AirportDTO;
import com.weatherrisk.service.AirportService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST Controller for Airport management.
 * Demonstrates Spring Boot layered architecture: Controller -> Service -> Repository -> Entity.
 * Consumes and produces DTOs only — never exposes JPA entities directly.
 *
 * READ operations (GET) are public.
 * WRITE operations (POST/PUT/DELETE) require ADMIN role via @PreAuthorize.
 */
@RestController
@RequestMapping("/api/airports")
@RequiredArgsConstructor
public class AirportController {

    private final AirportService airportService;

    @GetMapping
    public ResponseEntity<List<AirportDTO>> getAllAirports() {
        return ResponseEntity.ok(airportService.getAllAirports());
    }

    @GetMapping("/{id}")
    public ResponseEntity<AirportDTO> getAirportById(@PathVariable Long id) {
        return ResponseEntity.ok(airportService.getAirportById(id));
    }

    @GetMapping("/icao/{icaoCode}")
    public ResponseEntity<AirportDTO> getAirportByIcaoCode(@PathVariable String icaoCode) {
        return ResponseEntity.ok(airportService.getAirportByIcaoCode(icaoCode));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<AirportDTO> createAirport(@RequestBody AirportDTO dto) {
        AirportDTO created = airportService.createAirport(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<AirportDTO> updateAirport(@PathVariable Long id, @RequestBody AirportDTO dto) {
        return ResponseEntity.ok(airportService.updateAirport(id, dto));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteAirport(@PathVariable Long id) {
        airportService.deleteAirport(id);
        return ResponseEntity.noContent().build();
    }
}
