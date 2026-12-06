package com.weatherrisk.init;

import com.weatherrisk.entity.AircraftProfile;
import com.weatherrisk.entity.Airport;
import com.weatherrisk.entity.User;
import com.weatherrisk.entity.enums.Role;
import com.weatherrisk.repository.AircraftProfileRepository;
import com.weatherrisk.repository.AirportRepository;
import com.weatherrisk.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Populates initial test data on startup (airports with coordinates, aircraft profiles, and default accounts).
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    private final AirportRepository airportRepository;
    private final AircraftProfileRepository aircraftProfileRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        seedAirports();
        seedAircraftProfiles();
        seedUsers();
    }

    private void seedAirports() {
        // Major US Hubs
        saveAirportIfNotExists(Airport.builder()
                .icaoCode("KATL").name("Hartsfield-Jackson Atlanta International")
                .elevationFt(1026.0).runwayHeading(90).runwayLengthFt(12390.0)
                .latitude(33.6407).longitude(-84.4277).build());

        saveAirportIfNotExists(Airport.builder()
                .icaoCode("KJFK").name("John F. Kennedy International Airport")
                .elevationFt(13.0).runwayHeading(225).runwayLengthFt(14511.0)
                .latitude(40.6413).longitude(-73.7781).build());

        saveAirportIfNotExists(Airport.builder()
                .icaoCode("KORD").name("Chicago O'Hare International Airport")
                .elevationFt(672.0).runwayHeading(100).runwayLengthFt(10005.0)
                .latitude(41.9742).longitude(-87.9073).build());

        saveAirportIfNotExists(Airport.builder()
                .icaoCode("KDEN").name("Denver International Airport")
                .elevationFt(5434.0).runwayHeading(170).runwayLengthFt(16000.0)
                .latitude(39.8561).longitude(-104.6737).build());

        saveAirportIfNotExists(Airport.builder()
                .icaoCode("KSFO").name("San Francisco International Airport")
                .elevationFt(13.0).runwayHeading(280).runwayLengthFt(11870.0)
                .latitude(37.6213).longitude(-122.3790).build());

        saveAirportIfNotExists(Airport.builder()
                .icaoCode("KLAS").name("Harry Reid Las Vegas International")
                .elevationFt(2181.0).runwayHeading(80).runwayLengthFt(10265.0)
                .latitude(36.0840).longitude(-115.1537).build());

        saveAirportIfNotExists(Airport.builder()
                .icaoCode("KSEA").name("Seattle-Tacoma International Airport")
                .elevationFt(433.0).runwayHeading(160).runwayLengthFt(9426.0)
                .latitude(47.4502).longitude(-122.3088).build());

        // Major Indian Airports
        saveAirportIfNotExists(Airport.builder()
                .icaoCode("VIDP").name("Indira Gandhi International Airport, Delhi")
                .elevationFt(777.0).runwayHeading(110).runwayLengthFt(14852.0)
                .latitude(28.5562).longitude(77.1000).build());

        saveAirportIfNotExists(Airport.builder()
                .icaoCode("VABB").name("Chhatrapati Shivaji Maharaj International Airport, Mumbai")
                .elevationFt(39.0).runwayHeading(90).runwayLengthFt(11483.0)
                .latitude(19.0896).longitude(72.8656).build());

        saveAirportIfNotExists(Airport.builder()
                .icaoCode("VOBL").name("Kempegowda International Airport, Bengaluru")
                .elevationFt(3017.0).runwayHeading(90).runwayLengthFt(13123.0)
                .latitude(13.1986).longitude(77.7066).build());

        saveAirportIfNotExists(Airport.builder()
                .icaoCode("VOHS").name("Rajiv Gandhi International Airport, Hyderabad")
                .elevationFt(2024.0).runwayHeading(90).runwayLengthFt(13123.0)
                .latitude(17.2403).longitude(78.4294).build());

        saveAirportIfNotExists(Airport.builder()
                .icaoCode("VOCH").name("Chennai International Airport")
                .elevationFt(52.0).runwayHeading(70).runwayLengthFt(13350.0)
                .latitude(12.9941).longitude(80.1709).build());

        saveAirportIfNotExists(Airport.builder()
                .icaoCode("VOCC").name("Cochin International Airport")
                .elevationFt(30.0).runwayHeading(90).runwayLengthFt(11286.0)
                .latitude(10.1556).longitude(76.3917).build());

        saveAirportIfNotExists(Airport.builder()
                .icaoCode("VECC").name("Netaji Subhash Chandra Bose Airport, Kolkata")
                .elevationFt(16.0).runwayHeading(10).runwayLengthFt(11900.0)
                .latitude(22.6547).longitude(88.4467).build());

        saveAirportIfNotExists(Airport.builder()
                .icaoCode("VIJP").name("Jaipur International Airport")
                .elevationFt(1263.0).runwayHeading(270).runwayLengthFt(11500.0)
                .latitude(26.8242).longitude(75.8122).build());

        saveAirportIfNotExists(Airport.builder()
                .icaoCode("VAAH").name("Sardar Vallabhbhai Patel Airport, Ahmedabad")
                .elevationFt(189.0).runwayHeading(230).runwayLengthFt(11499.0)
                .latitude(23.0772).longitude(72.6347).build());
    }

    private void saveAirportIfNotExists(Airport airport) {
        airportRepository.findByIcaoCode(airport.getIcaoCode()).ifPresentOrElse(
                existing -> {
                    // Update coordinates if missing
                    if (existing.getLatitude() == null) {
                        existing.setLatitude(airport.getLatitude());
                        existing.setLongitude(airport.getLongitude());
                        airportRepository.save(existing);
                    }
                },
                () -> {
                    airportRepository.save(airport);
                    log.info("Seeded airport: {}", airport.getIcaoCode());
                }
        );
    }

    private void seedAircraftProfiles() {
        if (aircraftProfileRepository.count() > 0) return;

        // General Aviation
        aircraftProfileRepository.save(AircraftProfile.builder()
                .name("Cessna 172 Skyhawk")
                .maxCrosswindKt(15)
                .minVisibilitySm(3.0)
                .requiredRunwayLengthFt(1625.0)
                .cruiseSpeedKt(122.0)
                .fuelFlowKgPerHour(32.0)
                .cruiseAltitudeFt(8000.0)
                .climbRateFpm(720.0)
                .descentRateFpm(500.0)
                .build());

        aircraftProfileRepository.save(AircraftProfile.builder()
                .name("Piper PA-28-181 Archer")
                .maxCrosswindKt(17)
                .minVisibilitySm(3.0)
                .requiredRunwayLengthFt(1600.0)
                .cruiseSpeedKt(128.0)
                .fuelFlowKgPerHour(35.0)
                .cruiseAltitudeFt(9000.0)
                .climbRateFpm(750.0)
                .descentRateFpm(500.0)
                .build());

        // Commercial Jet
        aircraftProfileRepository.save(AircraftProfile.builder()
                .name("Boeing 737-800")
                .maxCrosswindKt(33)
                .minVisibilitySm(0.5)
                .requiredRunwayLengthFt(5000.0)
                .cruiseSpeedKt(455.0)
                .fuelFlowKgPerHour(2450.0)
                .cruiseAltitudeFt(36000.0)
                .climbRateFpm(2500.0)
                .descentRateFpm(1800.0)
                .build());

        // Widebody Jet
        aircraftProfileRepository.save(AircraftProfile.builder()
                .name("Airbus A350-900")
                .maxCrosswindKt(38)
                .minVisibilitySm(0.3)
                .requiredRunwayLengthFt(7200.0)
                .cruiseSpeedKt(490.0)
                .fuelFlowKgPerHour(5600.0)
                .cruiseAltitudeFt(39000.0)
                .climbRateFpm(2800.0)
                .descentRateFpm(2000.0)
                .build());

        log.info("Seeded benchmark aircraft profiles");
    }

    private void seedUsers() {
        if (userRepository.count() > 0) return;

        userRepository.save(User.builder()
                .username("admin")
                .passwordHash(passwordEncoder.encode("admin123"))
                .role(Role.ADMIN)
                .build());

        userRepository.save(User.builder()
                .username("user")
                .passwordHash(passwordEncoder.encode("password123"))
                .role(Role.USER)
                .build());

        log.info("Seeded default user accounts");
    }
}
