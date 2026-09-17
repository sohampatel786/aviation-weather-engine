package com.weatherrisk.controller;

import com.weatherrisk.dto.AircraftProfileDTO;
import com.weatherrisk.service.AircraftProfileService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST API for aircraft performance profiles.
 * Public reads, Admin-only writes.
 */
@RestController
@RequestMapping("/api/aircraft")
@RequiredArgsConstructor
public class AircraftProfileController {

    private final AircraftProfileService aircraftProfileService;

    // GET /api/aircraft — Public
    @GetMapping
    public ResponseEntity<List<AircraftProfileDTO>> getAllProfiles() {
        return ResponseEntity.ok(aircraftProfileService.getAllProfiles());
    }

    // GET /api/aircraft/{id} — Public
    @GetMapping("/{id}")
    public ResponseEntity<AircraftProfileDTO> getProfileById(@PathVariable Long id) {
        return ResponseEntity.ok(aircraftProfileService.getProfileById(id));
    }

    // POST /api/aircraft — Admin only
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<AircraftProfileDTO> createProfile(@Valid @RequestBody AircraftProfileDTO dto) {
        AircraftProfileDTO created = aircraftProfileService.createProfile(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    // PUT /api/aircraft/{id} — Admin only
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<AircraftProfileDTO> updateProfile(@PathVariable Long id, @Valid @RequestBody AircraftProfileDTO dto) {
        return ResponseEntity.ok(aircraftProfileService.updateProfile(id, dto));
    }

    // DELETE /api/aircraft/{id} — Admin only
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteProfile(@PathVariable Long id) {
        aircraftProfileService.deleteProfile(id);
        return ResponseEntity.noContent().build();
    }
}
