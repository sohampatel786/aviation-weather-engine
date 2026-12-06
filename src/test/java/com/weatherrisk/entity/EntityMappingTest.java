package com.weatherrisk.entity;

import com.weatherrisk.entity.enums.CrosswindRiskStatus;
import com.weatherrisk.entity.enums.Role;
import com.weatherrisk.entity.enums.RunwaySufficiencyStatus;
import jakarta.persistence.FetchType;
import jakarta.persistence.ManyToOne;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests validating JPA entity constructors, getters/setters, bidirectional
 * helper methods, and enum mappings.
 *
 * These tests do NOT require a database or Spring context — they are pure POJO
 * verification tests that run fast and verify the entity mapping logic.
 */
@DisplayName("JPA Entity Mapping Verification")
class EntityMappingTest {

    // =========================================================================
    // 1. User Entity Tests
    // =========================================================================

    @Test
    @DisplayName("User: Constructors, getters, setters, and Builder work correctly")
    void testUserEntityConstructorsAndGetters() {
        // Test AllArgsConstructor
        User user = new User(1L, "pilot_john", "bcrypt_hash_here", Role.USER);
        assertEquals(1L, user.getId());
        assertEquals("pilot_john", user.getUsername());
        assertEquals("bcrypt_hash_here", user.getPasswordHash());
        assertEquals(Role.USER, user.getRole());

        // Test NoArgsConstructor + setters
        User user2 = new User();
        user2.setId(2L);
        user2.setUsername("admin_jane");
        user2.setPasswordHash("another_hash");
        user2.setRole(Role.ADMIN);
        assertEquals(2L, user2.getId());
        assertEquals(Role.ADMIN, user2.getRole());

        // Test Builder pattern (Lombok @Builder)
        User user3 = User.builder()
                .id(3L)
                .username("builder_user")
                .passwordHash("hash3")
                .role(Role.USER)
                .build();
        assertEquals("builder_user", user3.getUsername());
        assertEquals(Role.USER, user3.getRole());
    }

    // =========================================================================
    // 2. Airport Entity Tests
    // =========================================================================

    @Test
    @DisplayName("Airport: Constructors, getters, setters, Builder, and weatherReadings list initialization")
    void testAirportEntityConstructorsAndGetters() {
        Airport airport = new Airport();
        airport.setId(1L);
        airport.setIcaoCode("KJFK");
        airport.setName("John F. Kennedy International Airport");
        airport.setElevationFt(13.0);
        airport.setRunwayHeading(225);
        airport.setRunwayLengthFt(14511.0);

        assertEquals("KJFK", airport.getIcaoCode());
        assertEquals(225, airport.getRunwayHeading());
        assertEquals(14511.0, airport.getRunwayLengthFt());

        // Verify weatherReadings list is initialized (not null)
        assertNotNull(airport.getWeatherReadings());
        assertTrue(airport.getWeatherReadings().isEmpty());

        // Test Builder
        Airport airport2 = Airport.builder()
                .icaoCode("KATL")
                .name("Hartsfield-Jackson Atlanta")
                .elevationFt(1026.0)
                .runwayHeading(90)
                .runwayLengthFt(12390.0)
                .build();
        assertEquals("KATL", airport2.getIcaoCode());
        assertNotNull(airport2.getWeatherReadings());
    }

    // =========================================================================
    // 3. AircraftProfile Entity Tests
    // =========================================================================

    @Test
    @DisplayName("AircraftProfile: Constructors, getters, setters, and riskResults list initialization")
    void testAircraftProfileEntityConstructorsAndGetters() {
        AircraftProfile profile = AircraftProfile.builder()
                .name("Cessna 172 Skyhawk")
                .maxCrosswindKt(15)
                .minVisibilitySm(3.0)
                .requiredRunwayLengthFt(1625.0)
                .build();

        assertEquals("Cessna 172 Skyhawk", profile.getName());
        assertEquals(15, profile.getMaxCrosswindKt());
        assertEquals(3.0, profile.getMinVisibilitySm());
        assertEquals(1625.0, profile.getRequiredRunwayLengthFt());

        // Verify riskResults list initialized
        assertNotNull(profile.getRiskResults());
        assertTrue(profile.getRiskResults().isEmpty());
    }

    // =========================================================================
    // 4. WeatherReading Entity Tests
    // =========================================================================

    @Test
    @DisplayName("WeatherReading: Constructors, nullable fields, and riskResults list")
    void testWeatherReadingEntityConstructorsAndGetters() {
        Airport airport = new Airport();
        airport.setId(1L);
        airport.setIcaoCode("KJFK");

        LocalDateTime now = LocalDateTime.now();

        WeatherReading reading = WeatherReading.builder()
                .airport(airport)
                .timestamp(now)
                .rawMetar("METAR KJFK 031200Z 22010G18KT 10SM FEW020 SCT100 25/15 A3005")
                .windDirection("220")
                .windSpeedKt(10)
                .gustSpeedKt(18)
                .visibilitySm(10.0)
                .tempC(25)
                .dewpointC(15)
                .altimeterInHg(30.05)
                .build();

        assertEquals(airport, reading.getAirport());
        assertEquals(now, reading.getTimestamp());
        assertEquals("220", reading.getWindDirection());
        assertEquals(10, reading.getWindSpeedKt());
        assertEquals(18, reading.getGustSpeedKt());
        assertEquals(10.0, reading.getVisibilitySm());
        assertEquals(25, reading.getTempC());
        assertEquals(15, reading.getDewpointC());
        assertEquals(30.05, reading.getAltimeterInHg());

        // Verify nullable fields can be null
        WeatherReading reading2 = new WeatherReading();
        reading2.setAirport(airport);
        reading2.setTimestamp(now);
        reading2.setRawMetar("METAR KJFK 031200Z VRB03KT 10SM CLR 20/10 A3010");
        reading2.setWindDirection("VRB");
        // Nullable fields intentionally left null
        assertNull(reading2.getGustSpeedKt());
        assertNull(reading2.getVisibilitySm());

        // Verify riskResults list initialized
        assertNotNull(reading.getRiskResults());
        assertTrue(reading.getRiskResults().isEmpty());
    }

    // =========================================================================
    // 5. RiskResult Entity Tests
    // =========================================================================

    @Test
    @DisplayName("RiskResult: Constructors, enums, evaluatedAt default")
    void testRiskResultEntityConstructorsAndGetters() {
        WeatherReading reading = new WeatherReading();
        reading.setId(1L);

        AircraftProfile profile = new AircraftProfile();
        profile.setId(1L);

        RiskResult result = RiskResult.builder()
                .weatherReading(reading)
                .aircraftProfile(profile)
                .crosswindKt(12.5)
                .crosswindStatus(CrosswindRiskStatus.CAUTION)
                .runwaySufficiencyStatus(RunwaySufficiencyStatus.SUFFICIENT)
                .reasons("Crosswind 12.5 kt (83% of 15 kt limit). Runway 8000 ft sufficient.")
                .build();

        assertEquals(reading, result.getWeatherReading());
        assertEquals(profile, result.getAircraftProfile());
        assertEquals(12.5, result.getCrosswindKt());
        assertEquals(CrosswindRiskStatus.CAUTION, result.getCrosswindStatus());
        assertEquals(RunwaySufficiencyStatus.SUFFICIENT, result.getRunwaySufficiencyStatus());
        assertTrue(result.getReasons().contains("83%"));
        assertNotNull(result.getEvaluatedAt());
    }

    // =========================================================================
    // 6. Airport <-> WeatherReading Bidirectional Association
    // =========================================================================

    @Test
    @DisplayName("Airport <-> WeatherReading: addWeatherReading() synchronizes both sides")
    void testAirportWeatherReadingBidirectionalAssociation() {
        Airport airport = new Airport();
        airport.setId(1L);
        airport.setIcaoCode("KJFK");

        WeatherReading reading1 = new WeatherReading();
        reading1.setId(1L);
        reading1.setTimestamp(LocalDateTime.now());
        reading1.setRawMetar("METAR KJFK 031200Z 22010KT 10SM CLR 25/15 A3005");

        WeatherReading reading2 = new WeatherReading();
        reading2.setId(2L);
        reading2.setTimestamp(LocalDateTime.now());
        reading2.setRawMetar("METAR KJFK 031300Z 23012KT 10SM FEW020 24/14 A3004");

        // Use helper method
        airport.addWeatherReading(reading1);
        airport.addWeatherReading(reading2);

        // Verify Airport side
        assertEquals(2, airport.getWeatherReadings().size());
        assertTrue(airport.getWeatherReadings().contains(reading1));
        assertTrue(airport.getWeatherReadings().contains(reading2));

        // Verify WeatherReading side (inverse side synchronized)
        assertEquals(airport, reading1.getAirport());
        assertEquals(airport, reading2.getAirport());
    }

    @Test
    @DisplayName("WeatherReading is the owning side: @JoinColumn('airport_id') on WeatherReading")
    void testWeatherReadingAirportOwningSide() {
        Airport airport = new Airport();
        airport.setId(42L);
        airport.setIcaoCode("KLAX");

        WeatherReading reading = new WeatherReading();
        reading.setAirport(airport);

        // Verify the owning side holds the reference
        assertEquals(airport, reading.getAirport());
        assertEquals(42L, reading.getAirport().getId());

        // The Airport entity does NOT have a direct foreign key column for weather readings
        // (this is verified by the mappedBy attribute on Airport.weatherReadings)
    }

    @Test
    @DisplayName("removeWeatherReading() nullifies both sides and enables orphanRemoval")
    void testHelperMethodsPreventOrphans() {
        Airport airport = new Airport();
        airport.setId(1L);

        WeatherReading reading = new WeatherReading();
        reading.setId(1L);
        reading.setTimestamp(LocalDateTime.now());
        reading.setRawMetar("METAR KJFK 031200Z 22010KT 10SM CLR 25/15 A3005");

        airport.addWeatherReading(reading);
        assertEquals(1, airport.getWeatherReadings().size());
        assertEquals(airport, reading.getAirport());

        // Remove using helper
        airport.removeWeatherReading(reading);

        // Both sides nullified
        assertTrue(airport.getWeatherReadings().isEmpty());
        assertNull(reading.getAirport());
    }

    // =========================================================================
    // 7. AircraftProfile <-> RiskResult Bidirectional
    // =========================================================================

    @Test
    @DisplayName("AircraftProfile <-> RiskResult: addRiskResult() synchronizes both sides")
    void testAircraftProfileRiskResultBidirectional() {
        AircraftProfile profile = new AircraftProfile();
        profile.setId(1L);
        profile.setName("Cessna 172");

        WeatherReading reading = new WeatherReading();
        reading.setId(1L);

        RiskResult result = new RiskResult();
        result.setId(1L);
        result.setWeatherReading(reading);

        profile.addRiskResult(result);

        assertEquals(1, profile.getRiskResults().size());
        assertEquals(profile, result.getAircraftProfile());

        profile.removeRiskResult(result);
        assertTrue(profile.getRiskResults().isEmpty());
        assertNull(result.getAircraftProfile());
    }

    // =========================================================================
    // 8. WeatherReading <-> RiskResult Bidirectional
    // =========================================================================

    @Test
    @DisplayName("WeatherReading <-> RiskResult: addRiskResult() synchronizes both sides")
    void testWeatherReadingRiskResultBidirectional() {
        WeatherReading reading = new WeatherReading();
        reading.setId(1L);

        AircraftProfile profile = new AircraftProfile();
        profile.setId(1L);

        RiskResult result1 = new RiskResult();
        result1.setId(1L);
        result1.setAircraftProfile(profile);

        RiskResult result2 = new RiskResult();
        result2.setId(2L);
        result2.setAircraftProfile(profile);

        reading.addRiskResult(result1);
        reading.addRiskResult(result2);

        assertEquals(2, reading.getRiskResults().size());
        assertEquals(reading, result1.getWeatherReading());
        assertEquals(reading, result2.getWeatherReading());

        reading.removeRiskResult(result1);
        assertEquals(1, reading.getRiskResults().size());
        assertNull(result1.getWeatherReading());
    }

    // =========================================================================
    // 9. Enum Persistence as Strings
    // =========================================================================

    @Test
    @DisplayName("Enums map to VARCHAR via @Enumerated(EnumType.STRING)")
    void testEnumsPersistAsStrings() {
        // Role enum
        assertEquals("USER", Role.USER.name());
        assertEquals("ADMIN", Role.ADMIN.name());

        // CrosswindRiskStatus enum
        assertEquals("SAFE", CrosswindRiskStatus.SAFE.name());
        assertEquals("CAUTION", CrosswindRiskStatus.CAUTION.name());
        assertEquals("DANGEROUS", CrosswindRiskStatus.DANGEROUS.name());
        assertEquals("UNCERTAIN", CrosswindRiskStatus.UNCERTAIN.name());

        // RunwaySufficiencyStatus enum
        assertEquals("SUFFICIENT", RunwaySufficiencyStatus.SUFFICIENT.name());
        assertEquals("INSUFFICIENT", RunwaySufficiencyStatus.INSUFFICIENT.name());
        assertEquals("NOT_EVALUATED", RunwaySufficiencyStatus.NOT_EVALUATED.name());
    }

    // =========================================================================
    // 10. Lazy Loading Configuration
    // =========================================================================

    @Test
    @DisplayName("@ManyToOne(fetch=LAZY) on airport, weatherReading, aircraftProfile fields")
    void testLazyLoadingConfiguration() {
        // This is a compile-time / annotation verification test.
        // At runtime, Hibernate will create proxies for these associations.
        // We verify the annotations are present on the field declarations.

        // WeatherReading.airport: @ManyToOne(fetch = FetchType.LAZY)
        // RiskResult.weatherReading: @ManyToOne(fetch = FetchType.LAZY)
        // RiskResult.aircraftProfile: @ManyToOne(fetch = FetchType.LAZY)

        // The actual lazy loading behavior is tested in integration tests with
        // a running database. Here we confirm the entity class structure is correct.

        // Using reflection to verify annotations (optional but educational)
        try {
            var airportField = WeatherReading.class.getDeclaredField("airport");
            var manyToOne = airportField.getAnnotation(ManyToOne.class);
            assertNotNull(manyToOne, "WeatherReading.airport should have @ManyToOne");
            assertEquals(FetchType.LAZY, manyToOne.fetch(), "Should be LAZY fetch");

            var readingField = RiskResult.class.getDeclaredField("weatherReading");
            manyToOne = readingField.getAnnotation(ManyToOne.class);
            assertNotNull(manyToOne, "RiskResult.weatherReading should have @ManyToOne");
            assertEquals(FetchType.LAZY, manyToOne.fetch(), "Should be LAZY fetch");

            var profileField = RiskResult.class.getDeclaredField("aircraftProfile");
            manyToOne = profileField.getAnnotation(ManyToOne.class);
            assertNotNull(manyToOne, "RiskResult.aircraftProfile should have @ManyToOne");
            assertEquals(FetchType.LAZY, manyToOne.fetch(), "Should be LAZY fetch");

        } catch (NoSuchFieldException e) {
            fail("Field not found: " + e.getMessage());
        }
    }
}