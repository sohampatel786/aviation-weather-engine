package com.weatherrisk.controller;

import com.weatherrisk.dto.AircraftProfileDTO;
import com.weatherrisk.service.AircraftProfileService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST Controller for Aircraft Profile management.
 *
 * READ operations (GET) are public.
 * WRITE operations (POST/PUT/DELETE) require ADMIN role via @PreAuthorize.
 */
@RestController
@RequestMapping("/api/aircraft")
@RequiredArgsConstructor
public class AircraftProfileController {

    private final AircraftProfileService aircraftProfileService;

    @GetMapping
    public ResponseEntity<List<AircraftProfileDTO>> getAllProfiles() {
        return ResponseEntity.ok(aircraftProfileService.getAllProfiles());
    }

    @GetMapping("/{id}")
    public ResponseEntity<AircraftProfileDTO> getProfileById(@PathVariable Long id) {
        return ResponseEntity.ok(aircraftProfileService.getProfileById(id));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<AircraftProfileDTO> createProfile(@RequestBody AircraftProfileDTO dto) {
        AircraftProfileDTO created = aircraftProfileService.createProfile(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<AircraftProfileDTO> updateProfile(@PathVariable Long id, @RequestBody AircraftProfileDTO dto) {
        return ResponseEntity.ok(aircraftProfileService.updateProfile(id, dto));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteProfile(@PathVariable Long id) {
        aircraftProfileService.deleteProfile(id);
        return ResponseEntity.noContent().build();
    }
}
