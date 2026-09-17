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
 * DataInitializer runs on Spring Boot application startup.
 * Seeds standard benchmark airports, aircraft profiles, and default user/admin accounts into MySQL.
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
        log.info("Checking and seeding standard airports into database...");

        saveAirportIfNotExists(Airport.builder()
                .icaoCode("KATL")
                .name("Hartsfield-Jackson Atlanta International")
                .elevationFt(1026.0)
                .runwayHeading(90)
                .runwayLengthFt(12390.0)
                .build());

        saveAirportIfNotExists(Airport.builder()
                .icaoCode("KJFK")
                .name("John F. Kennedy International Airport")
                .elevationFt(13.0)
                .runwayHeading(225)
                .runwayLengthFt(14511.0)
                .build());

        saveAirportIfNotExists(Airport.builder()
                .icaoCode("KORD")
                .name("Chicago O'Hare International Airport")
                .elevationFt(672.0)
                .runwayHeading(100)
                .runwayLengthFt(10005.0)
                .build());

        saveAirportIfNotExists(Airport.builder()
                .icaoCode("KDEN")
                .name("Denver International Airport")
                .elevationFt(5434.0)
                .runwayHeading(170)
                .runwayLengthFt(16000.0)
                .build());

        saveAirportIfNotExists(Airport.builder()
                .icaoCode("KSFO")
                .name("San Francisco International Airport")
                .elevationFt(13.0)
                .runwayHeading(280)
                .runwayLengthFt(11870.0)
                .build());

        saveAirportIfNotExists(Airport.builder()
                .icaoCode("KLAS")
                .name("Harry Reid Las Vegas International")
                .elevationFt(2181.0)
                .runwayHeading(80)
                .runwayLengthFt(10265.0)
                .build());

        saveAirportIfNotExists(Airport.builder()
                .icaoCode("KSEA")
                .name("Seattle-Tacoma International Airport")
                .elevationFt(433.0)
                .runwayHeading(160)
                .runwayLengthFt(9426.0)
                .build());

        // Major Indian Airports
        saveAirportIfNotExists(Airport.builder()
                .icaoCode("VOBL")
                .name("Kempegowda International Airport, Bengaluru")
                .elevationFt(3017.0)
                .runwayHeading(90)
                .runwayLengthFt(13123.0)
                .build());

        saveAirportIfNotExists(Airport.builder()
                .icaoCode("VIDP")
                .name("Indira Gandhi International Airport, Delhi")
                .elevationFt(777.0)
                .runwayHeading(110)
                .runwayLengthFt(14852.0)
                .build());

        saveAirportIfNotExists(Airport.builder()
                .icaoCode("VABB")
                .name("Chhatrapati Shivaji Maharaj International Airport, Mumbai")
                .elevationFt(39.0)
                .runwayHeading(90)
                .runwayLengthFt(11483.0)
                .build());

        saveAirportIfNotExists(Airport.builder()
                .icaoCode("VOCC")
                .name("Cochin International Airport")
                .elevationFt(30.0)
                .runwayHeading(90)
                .runwayLengthFt(11286.0)
                .build());

        saveAirportIfNotExists(Airport.builder()
                .icaoCode("VOHS")
                .name("Rajiv Gandhi International Airport, Hyderabad")
                .elevationFt(2024.0)
                .runwayHeading(90)
                .runwayLengthFt(13123.0)
                .build());

        saveAirportIfNotExists(Airport.builder()
                .icaoCode("VOCH")
                .name("Chennai International Airport")
                .elevationFt(52.0)
                .runwayHeading(70)
                .runwayLengthFt(13350.0)
                .build());
    }

    private void saveAirportIfNotExists(Airport airport) {
        if (!airportRepository.existsByIcaoCode(airport.getIcaoCode())) {
            airportRepository.save(airport);
            log.info("Seeded airport: {}", airport.getIcaoCode());
        }
    }

    private void seedAircraftProfiles() {
        if (aircraftProfileRepository.count() > 0) {
            log.info("Aircraft profiles already populated. Skipping seed.");
            return;
        }

        log.info("Seeding standard benchmark aircraft profiles...");

        // General Aviation Trainer 1: Cessna 172 Skyhawk
        aircraftProfileRepository.save(AircraftProfile.builder()
                .name("Cessna 172 Skyhawk")
                .maxCrosswindKt(15)
                .minVisibilitySm(3.0)
                .requiredRunwayLengthFt(1625.0)
                .build());

        // General Aviation Trainer 2: Piper PA-28-181 Archer
        aircraftProfileRepository.save(AircraftProfile.builder()
                .name("Piper PA-28-181 Archer")
                .maxCrosswindKt(17)
                .minVisibilitySm(3.0)
                .requiredRunwayLengthFt(1600.0)
                .build());

        // Commercial Airliner: Boeing 737-800
        aircraftProfileRepository.save(AircraftProfile.builder()
                .name("Boeing 737-800")
                .maxCrosswindKt(33)
                .minVisibilitySm(0.5)
                .requiredRunwayLengthFt(5000.0)
                .build());

        log.info("Successfully seeded 3 aircraft profiles.");
    }

    private void seedUsers() {
        if (userRepository.count() > 0) {
            log.info("Users already populated in database. Skipping seed.");
            return;
        }

        log.info("Seeding default authentication user accounts...");

        // Default Admin account: admin / admin123 (Role.ADMIN)
        userRepository.save(User.builder()
                .username("admin")
                .passwordHash(passwordEncoder.encode("admin123"))
                .role(Role.ADMIN)
                .build());

        // Default Standard User account: user / password123 (Role.USER)
        userRepository.save(User.builder()
                .username("user")
                .passwordHash(passwordEncoder.encode("password123"))
                .role(Role.USER)
                .build());

        log.info("Successfully seeded default accounts: 'admin' (ADMIN) and 'user' (USER).");
    }
}
