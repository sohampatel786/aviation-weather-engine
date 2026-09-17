# Aviation Weather Parser & Route Risk Engine — Test Documentation

**Project Path:** `C:\Users\patel\aviation-weather-engine`  
**Build Tool:** Maven (use `./mvnw` wrapper)  
**Java Version:** 17  
**Test Framework:** JUnit 5 (Jupiter) + Spring Boot Test

---

## Quick Reference: How to Run Tests

### Run All Tests (Phase 1 + Phase 2 + Phase 3 + Phase 4)
```bash
cd C:\Users\patel\aviation-weather-engine
./mvnw test
# Expected: Tests run: 108, Failures: 0, Errors: 0, Skipped: 0
```

### Run Only Phase 1 Tests (Pure Java, No Spring Context)
```bash
./mvnw test -Dtest=com.aviation.core.**
# Expected: Tests run: 45, Failures: 0
```

### Run Only Phase 2 Tests (Spring Context, Entities, Repositories)
```bash
./mvnw test -Dtest=com.weatherrisk.entity.EntityMappingTest
# Expected: Tests run: 12, Failures: 0
```

### Run Only Phase 3 Tests (Mockito + MockMvc)
```bash
./mvnw test -Dtest=com.weatherrisk.service.WeatherRiskServiceTest
./mvnw test -Dtest=com.weatherrisk.controller.AirportControllerTest
./mvnw test -Dtest=com.weatherrisk.controller.RouteRiskControllerTest
# Expected: Tests run: 19, Failures: 0
```

### Run Only Phase 4 Tests (JWT, RBAC & Security)
```bash
./mvnw test -Dtest=com.weatherrisk.security.**
./mvnw test -Dtest=com.weatherrisk.controller.AuthControllerTest
# Expected: Tests run: 32, Failures: 0
```

### Run Specific Test Class
```bash
./mvnw test -Dtest=MetarParserTest
./mvnw test -Dtest=CrosswindCalculatorTest
./mvnw test -Dtest=RunwayLengthCalculatorTest
./mvnw test -Dtest=EntityMappingTest
./mvnw test -Dtest=WeatherRiskServiceTest
./mvnw test -Dtest=AirportControllerTest
./mvnw test -Dtest=RouteRiskControllerTest
```

### Run With Verbose Output
```bash
./mvnw test -q=false
```

---

## Phase 1 — Core Parsing & Calculation Logic (45 Tests)

**Package:** `com.aviation.core.parser`, `com.aviation.core.calc`  
**Characteristics:** Pure Java, no Spring context, runs in < 2 seconds

### 1.1 MetarParserTest — 17 Tests

| # | Test Method | METAR Sample | Purpose |
|---|-------------|--------------|---------|
| 1 | `testParseAtlantaFullObservation` | `METAR KATL 021852Z 24005KT 10SM SCT060TCU BKN090 BKN250 35/21 A3009` | Full observation with convective clouds (TCU), multiple layers, high temp |
| 2 | `testParseJfkGustyWind` | `METAR KJFK 021851Z 21010G18KT 10SM FEW250 32/18 A3012` | Wind gust extraction (G18KT) |
| 3 | `testParseChicagoOhareGusty` | `METAR KORD 021851Z 20012G20KT 10SM SCT060 BKN250 34/20 A3005` | Multiple cloud decks + gust |
| 4 | `testParseDenverVariableWind` | `METAR KDEN 021853Z VRB03KT 10SM FEW090 SCT200 32/09 A3023` | Variable wind direction (VRB) |
| 5 | `testParseLasVegasCalmClear` | `METAR KLAS 021856Z 00000KT 10SM CLR 42/02 A2985` | Calm wind (00000KT) + clear sky (CLR) |
| 6 | `testParseSanFranciscoFogLowVisibility` | `METAR KSFO 021856Z 28008KT 1/2SM FG OVC002 14/13 A3010` | Fractional visibility (1/2SM) + low overcast |
| 7 | `testParseNewarkMixedFractionVisibility` | `METAR KEWR 021853Z 17012KT 1 1/2SM BR SCT008 OVC015 26/24 A2998` | Mixed fraction visibility (1 1/2SM) |
| 8 | `testParseFairbanksSubZeroTemperatures` | `METAR KFAI 021853Z 02010KT 10SM OVC030 M12/M15 A2995` | Negative temperatures via M prefix (M12 = -12°C) |
| 9 | `testParseSpeciSpecialReport` | `SPECI KJFK 022000Z 18015G25KT 3SM -RA BKN020 OVC040 28/22 A2990` | SPECI (special report) prefix + rain + gust |
| 10 | `testParseLosAngelesStandardVfr` | `METAR KLAX 021853Z 25009KT 10SM FEW015 SCT200 24/16 A2996` | Standard coastal VFR conditions |
| 11 | `testParseMiamiTropicalWithCb` | `METAR KMIA 021853Z 13008KT 10SM SCT025CB BKN080 33/25 A3002` | Cumulonimbus (CB) suffix on cloud layer |
| 12 | `testParseSeattleClearSkySkc` | `METAR KSEA 021853Z 01006KT 10SM SKC 22/11 A3018` | SKC (clear sky) notation variant |
| 13 | `testParseTruncatedMetarDoesNotThrow` | `METAR KXXX 021800Z` | Truncated METAR - returns partial data, no exception |
| 14 | `testParseNullInputReturnsNull` | `null` | Null safety |
| 15 | `testParseEmptyStringReturnsNull` | `""` / `"   "` | Empty/whitespace safety |
| 16 | `testParseMixedSignTemperatures` | `METAR KMSP 021853Z 31012KT 10SM OVC040 M01/02 A3000` | Negative temp + positive dewpoint |
| 17 | `testParseQuarterMileVisibility` | `METAR KBOS 021853Z 04015KT 1/4SM +SN FZFG OVC004 M03/M05 A2970` | Extreme visibility (1/4SM) + freezing fog |

**What Each Test Validates:**
- ICAO code extraction
- Timestamp parsing (DDHHMMZ format)
- Wind: direction (degrees or VRB), speed, optional gust
- Visibility: integer, fractional (1/2SM), mixed (1 1/2SM), and 10+
- Cloud layers: FEW/SCT/BKN/OVC with altitude × 100 ft, CB/TCU suffixes, CLR/SKC
- Temperature/dewpoint: M prefix for negatives
- Altimeter: A3009 → 30.09 inHg
- Never throws on malformed/missing data (returns nulls/partials)

### 1.2 CrosswindCalculatorTest — 15 Tests

| # | Test Method | Scenario | Expected |
|---|-------------|----------|----------|
| 1 | `testDirectCrosswind90Degrees` | Wind 270° @ 20kt, RWY 18 (180°), limit 25kt | 20kt crosswind, CAUTION (80% of limit) |
| 2 | `testPureHeadwindZeroDegrees` | Wind 360° @ 15kt, RWY 36 (360°) | 0kt crosswind, SAFE |
| 3 | `testAngle45Degrees` | Wind 225° @ 20kt, RWY 18 (180°) | ~14.14kt (20×sin45°), SAFE |
| 4 | `testVariableWindUncertainty` | VRB 10kt, limit 15kt | ~7kt (conservative 0.7×), SAFE, `uncertainWind=true` |
| 5 | `testCalmWind` | Calm (00000KT) | 0kt, SAFE, "calm" in reason |
| 6 | `testExceedsLimitDangerous` | Wind 270° @ 30kt, RWY 18, limit 20kt | 30kt, DANGEROUS |
| 7 | `testNearLimitCaution` | Wind 270° @ 20kt, RWY 18, limit 22kt | 20kt (90.9%), CAUTION |
| 8 | `testGustyCrosswindExceedsLimit` | Steady 15kt, gust 25kt, limit 20kt | DANGEROUS (gust exceeds) |
| 9 | `testAngleNormalizationOver180` | Wind 10°, RWY 350° (340° raw → 20° norm) | ~5.13kt, SAFE |
| 10 | `testTailwindComponent` | Wind 180°, RWY 36 | 0kt, SAFE (sin180°=0) |
| 11 | `testAngle30Degrees` | Wind 210°, RWY 18 (30° diff) | 10kt (20×sin30°), SAFE |
| 12 | `testAngle135NormalizesTo45` | Wind 315°, RWY 18 (135° raw → 45° norm) | ~14.14kt (sin135°=sin45°) |
| 13 | `testAtSixtyPercentThreshold` | Exactly 60% of limit | SAFE (boundary is <60% for SAFE) |
| 14 | `testJustAboveSixtyPercent` | 64% of limit | CAUTION |
| 15 | `testAtLimitIsCaution` | Exactly at limit | CAUTION (not DANGEROUS) |

**Algorithm Verified:**
- Crosswind = windSpeed × sin(|windDir - runwayHeading|) normalized to 0-180°
- VRB wind: conservative 0.7 multiplier with `uncertainWind=true`
- Thresholds: ≤60% limit → SAFE, ≤100% → CAUTION, >100% → DANGEROUS
- Gust crosswind uses same angle; if gust exceeds limit → DANGEROUS

### 1.3 RunwayLengthCalculatorTest — 13 Tests

| # | Test Method | Required | Available | Elev | Temp | Expected |
|---|-------------|----------|-----------|------|------|----------|
| 1 | `testSufficientRunwaySafe` | 5000 | 8000 | 0 | 15 | SAFE (60% margin) |
| 2 | `testSufficientRunwayMarginally` | 6000 | 7000 | 0 | 15 | SAFE (14.3% margin) |
| 3 | `testMarginalRunwayCaution` | 7200 | 7500 | 0 | 15 | CAUTION (4% margin) |
| 4 | `testExactMatchRunwayCaution` | 7000 | 7000 | 0 | 15 | CAUTION (0% margin) |
| 5 | `testTenPercentMarginBoundarySafe` | 6300 | 7000 | 0 | 15 | SAFE (exactly 10%) |
| 6 | `testJustUnderTenPercentMarginCaution` | 6365 | 7000 | 0 | 15 | CAUTION (~9.98%) |
| 7 | `testInsufficientRunwayDangerous` | 9000 | 7000 | 0 | 15 | DANGEROUS (short 2000ft) |
| 8 | `testSmallDeficitRunwayDangerous` | 7100 | 7000 | 0 | 15 | DANGEROUS |
| 9 | `testZeroAvailableRunway` | 5000 | 0 | 0 | 15 | DANGEROUS |
| 10 | `testZeroRequiredLength` | 0 | 5000 | 0 | 15 | DANGEROUS |
| 11 | `testNegativeValues` | -100 / 5000 | 5000 / -100 | 0 | 15 | DANGEROUS |
| 12 | `testElevationTempParametersAccepted` | 5000 | 8000 | 5000/-200/14000 | 40/-20/50 | No exception |
| 13 | `testAdjustedLengthEqualsInput` | 6000 | 8000 | 5000 | 40 | adjusted = 6000 (no density altitude yet) |

**Margin Formula:** `(available - required) / required × 100%`
- SAFE: margin ≥ 10%
- CAUTION: 0% ≤ margin < 10%
- DANGEROUS: margin < 0% (required > available)
- TODO: Density altitude adjustment using elevation + temperature (Phase 3+)

---

## Phase 2 — Spring Boot, JPA Entities, Repositories

**Package:** `com.weatherrisk.entity`, `com.weatherrisk.repository`, `com.weatherrisk.config`  
**Characteristics:** Requires Spring context, MySQL database (local), tests use `@SpringBootTest`

### 2.1 EntityMappingTest — 12 Tests (New)

**File:** `src/test/java/com/weatherrisk/entity/EntityMappingTest.java`

| # | Test Method | Purpose |
|---|-------------|---------|
| 1 | `testUserEntityConstructorsAndGetters` | Verify User entity: ID auto-generated, username unique, role enum mapping |
| 2 | `testAirportEntityConstructorsAndGetters` | Verify Airport fields: icaoCode unique, elevation/heading/length, weatherReadings list init |
| 3 | `testAircraftProfileEntityConstructorsAndGetters` | Verify AircraftProfile: maxCrosswindKt, requiredRunwayLengthFt, riskResults list init |
| 4 | `testWeatherReadingEntityConstructorsAndGetters` | Verify WeatherReading: windDirection String (allows VRB), nullable fields, rawMetar |
| 5 | `testRiskResultEntityConstructorsAndGetters` | Verify RiskResult: crosswind/runway enums, reasons String, evaluatedAt default |
| 6 | `testAirportWeatherReadingBidirectionalAssociation` | **Critical**: `airport.addWeatherReading(reading)` sets both sides, `mappedBy` works |
| 7 | `testWeatherReadingAirportOwningSide` | **Critical**: WeatherReading `@JoinColumn("airport_id")` is owning side; Airport is inverse |
| 8 | `testAircraftProfileRiskResultBidirectional` | `aircraftProfile.addRiskResult(result)` maintains both sides |
| 9 | `testWeatherReadingRiskResultBidirectional` | `reading.addRiskResult(result)` maintains both sides |
| 10 | `testEnumsPersistAsStrings` | Role, CrosswindRiskStatus, RunwaySufficiencyStatus use `@Enumerated(STRING)` |
| 11 | `testLazyLoadingConfiguration` | `@ManyToOne(fetch=LAZY)` on airport, weatherReading, aircraftProfile |
| 12 | `testHelperMethodsPreventOrphans` | `removeWeatherReading()` nullifies both sides, `orphanRemoval=true` works |

### 2.2 Repository Integration Tests (Manual/Optional)

**File:** `src/test/java/com/weatherrisk/repository/RepositoryIntegrationTest.java`  
*(Requires running MySQL - marked `@Disabled` by default for CI)*

| # | Test Method | Repository | Query Method |
|---|-------------|------------|--------------|
| 1 | `testUserRepositoryFindByUsername` | UserRepository | `findByUsername` |
| 2 | `testAirportRepositoryFindByIcaoCode` | AirportRepository | `findByIcaoCode` |
| 3 | `testWeatherReadingRepositoryFindByAirportIdOrderByTimestampDesc` | WeatherReadingRepository | `findByAirportIdOrderByTimestampDesc` |
| 4 | `testRiskResultRepositoryFindByWeatherReadingId` | RiskResultRepository | `findByWeatherReadingId` |
| 5 | `testRiskResultRepositoryFindByAircraftProfileId` | RiskResultRepository | `findByAircraftProfileId` |

---

## Manual Verification Procedures

### Phase 1 Manual Verification

1. **Verify All 45 Tests Pass**
   ```bash
   ./mvnw test
   # Look for: Tests run: 45, Failures: 0, Errors: 0, Skipped: 0
   # BUILD SUCCESS
   ```

2. **Spot-Check Crosswind Math (Calculator)**
   - Wind 270° @ 20kt on RWY 18 (180°): crosswind = 20 × sin(90°) = 20.0kt
   - Wind 225° @ 20kt on RWY 18 (180°): crosswind = 20 × sin(45°) = 14.14kt
   - Wind 180° @ 20kt on RWY 36 (360°): crosswind = 20 × sin(180°) = 0kt

3. **Verify METAR Parser Edge Cases**
   - Run MetarParserTest with a debugger on `testParseTruncatedMetarDoesNotThrow`
   - Confirm no exception, fields like windDirection/visibility remain null

4. **Run Single Test Repeatedly**
   ```bash
   ./mvnw test -Dtest=MetarParserTest#testParseSanFranciscoFogLowVisibility
   ```

### Phase 2 Manual Verification

1. **Start MySQL Database**
   ```bash
   # Windows (if MySQL service not running)
   net start mysql80
   # or via MySQL Workbench / Services.msc
   ```

2. **Update application.properties with Real Credentials**
   Edit `src/main/resources/application.properties`:
   ```properties
   spring.datasource.username=root
   spring.datasource.password=your_actual_mysql_password
   ```

3. **Compile and Verify Startup**
   ```bash
   ./mvnw clean compile
   ./mvnw spring-boot:run
   ```
   - Watch console for:
     - `Hibernate: create table airports ...`
     - `Hibernate: create table users ...`
     - `Hibernate: create table aircraft_profiles ...`
     - `Hibernate: create table weather_readings ...`
     - `Hibernate: create table risk_results ...`
   - No red ERROR lines about circular references or dialect mismatch

4. **Verify Schema in MySQL**
   ```sql
   USE aviation_weather_db;
   SHOW TABLES;
   DESCRIBE airports;
   DESCRIBE weather_readings;
   DESCRIBE risk_results;
   SELECT * FROM airports;
   ```
   Verify:
   - `weather_readings` has `airport_id` FK column (owning side)
   - `airports` has NO `weather_reading_id` column (inverse side)
   - `risk_results` has both `weather_reading_id` and `aircraft_profile_id` FKs
   - Enum columns store string values (e.g., 'SAFE', 'CAUTION', 'USER', 'ADMIN')

5. **Run Entity Mapping Tests**
   ```bash
   ./mvnw test -Dtest=EntityMappingTest
   ```

6. **Run Full Test Suite (Phase 1 + Phase 2)**
   ```bash
   ./mvnw test
   # Should show: Tests run: 57+ (45 Phase 1 + 12 Phase 2 entity tests)
   ```

---

## Phase 3 — Service Layer, DTOs, Controllers & NOAA Integration (19 Tests)

**Package:** `com.weatherrisk.service`, `com.weatherrisk.controller`  
**Characteristics:** Mockito unit tests and MockMvc integration tests

### 3.1 WeatherRiskServiceTest — 9 Tests (Mockito Unit Tests)

| # | Test Method | Scenario | Validates |
|---|-------------|----------|-----------|
| 1 | `testEvaluateRiskWithLiveNoaaData` | Live NOAA METAR returned from API | Uses live data, computes crosswind & runway margin, persists WeatherReading and RiskResult, sets `liveDataUsed=true` |
| 2 | `testEvaluateRiskFallbackToHistoricalData` | NOAA API returns null/unreachable | Falls back to latest DB WeatherReading, sets `liveDataUsed=false` |
| 3 | `testEvaluateRiskAirportNotFound` | Invalid airport ICAO code | Throws `IllegalArgumentException` with clear error message |
| 4 | `testEvaluateRiskAircraftProfileNotFound` | Invalid aircraft profile ID | Throws `IllegalArgumentException` with clear error message |
| 5 | `testEvaluateRiskNoNoaaNoHistory` | NOAA down and no DB history | Throws `IllegalArgumentException` with explanation |
| 6 | `testEvaluateRiskUncertainCrosswind` | Variable wind (VRB) | Sets `CrosswindRiskStatus.UNCERTAIN` |
| 7 | `testEvaluateRiskDangerousCrosswind` | Crosswind exceeds aircraft limit | Sets `CrosswindRiskStatus.DANGEROUS` |
| 8 | `testEvaluateRiskInsufficientRunway` | Required runway > available runway | Sets `RunwaySufficiencyStatus.INSUFFICIENT` |
| 9 | `testEvaluateRiskMissingFields` | Missing ICAO or aircraft ID | Throws `IllegalArgumentException` |

### 3.2 AirportControllerTest — 6 Tests (MockMvc Integration Tests)

| # | Test Method | Endpoint | HTTP Status |
|---|-------------|----------|-------------|
| 1 | `testGetAllAirports` | `GET /api/airports` | 200 OK, returns JSON array of AirportDTOs |
| 2 | `testGetAirportById` | `GET /api/airports/1` | 200 OK, returns single AirportDTO |
| 3 | `testGetAirportByIcaoCode` | `GET /api/airports/icao/KATL` | 200 OK, returns AirportDTO |
| 4 | `testCreateAirport` | `POST /api/airports` | 201 CREATED, creates and returns AirportDTO |
| 5 | `testUpdateAirport` | `PUT /api/airports/1` | 200 OK, updates and returns updated AirportDTO |
| 6 | `testDeleteAirport` | `DELETE /api/airports/1` | 204 NO CONTENT, deletes airport |

### 3.3 RouteRiskControllerTest — 4 Tests (MockMvc Integration Tests)

| # | Test Method | Endpoint | Payload | Expected |
|---|-------------|----------|---------|----------|
| 1 | `testEvaluateRoute` | `POST /api/route/evaluate` | `["KJFK","KATL","KORD"]` + aircraftId | 200 OK, 3 leg evaluations, overall risk rollup |
| 2 | `testEvaluateRouteWithDangerousLeg` | `POST /api/route/evaluate` | `["KATL","KSFO"]` where KSFO is DANGEROUS | 200 OK, `overallRiskLevel: "DANGEROUS"` |
| 3 | `testEvaluateRouteEmptyList` | `POST /api/route/evaluate` | Empty ICAO list `[]` | 400 BAD REQUEST from GlobalExceptionHandler |
| 4 | `testEvaluateRouteMissingAircraftId` | `POST /api/route/evaluate` | Missing aircraft ID | 400 BAD REQUEST from GlobalExceptionHandler |

---

## Test Dependencies & Architecture Notes

### Why Phase 1 Tests Don't Use Spring
- Pure domain logic = fast, deterministic, no external dependencies
- Tests can run in parallel in CI without database
- Demonstrates separation of concerns: business logic ≠ persistence framework

### Why Phase 2 Tests Need Spring Context
- JPA repositories are Spring-managed proxies
- Entity relationships require Hibernate session/transaction
- `@SpringBootTest` loads full ApplicationContext (~5-10s startup)

### Lombok on Entities — Critical Configuration
```xml
<!-- pom.xml maven-compiler-plugin -->
<annotationProcessorPaths>
    <path>
        <groupId>org.projectlombok</groupId>
        <artifactId>lombok</artifactId>
        <version>${lombok.version}</version>
    </path>
</annotationProcessorPaths>
```
- Use `@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder`
- **Never** `@Data` on entities with `@OneToMany` / `@ManyToOne`
- `@ToString.Exclude` and `@EqualsAndHashCode.Exclude` on collection fields if needed

### Spring Security in Phase 2
- `SecurityConfig` permits all requests (`.anyRequest().permitAll()`)
- No authentication required for `/actuator/health`, `/h2-console`, or future endpoints
- Phase 4/5 will replace with JWT + RBAC + method security

---

## CI/CD Integration Notes

```yaml
# Example GitHub Actions snippet
- name: Run Phase 1 Tests
  run: ./mvnw test -Dtest=com.aviation.core.**

- name: Run Phase 2 Tests (requires MySQL service)
  run: ./mvnw test -Dtest=com.weatherrisk.entity.EntityMappingTest
```

**MySQL Service for CI:**
```yaml
services:
  mysql:
    image: mysql:8.0
    env:
      MYSQL_ROOT_PASSWORD: testpass
      MYSQL_DATABASE: aviation_weather_db
    ports:
      - 3306:3306
    options: >-
      --health-cmd="mysqladmin ping -h localhost"
      --health-interval=10s
      --health-timeout=5s
      --health-retries=3
```

---

## Phase 5 — React SPA Frontend & Interactive Cockpit Dashboard

**Location:** `frontend/` directory  
**Tech Stack:** React 18, Vite 5, Tailwind CSS v4, Lucide Icons, Axios  
**Port:** `http://localhost:5173` (with `/api` proxy to `http://localhost:8080`)

### 5.1 Frontend Component Architecture

| Component | File Path | Purpose |
|---|---|---|
| `RunwayCompass` | `src/components/RunwayCompass.jsx` | Dynamic 360° SVG vector compass rendering runway heading, wind vector arrow, trigonometric crosswind/headwind breakdown, and risk arc |
| `RunwaySufficiencyBar` | `src/components/RunwaySufficiencyBar.jsx` | Visual runway gauge comparing required vs available length with safety margin % |
| `SingleAirportRisk` | `src/components/SingleAirportRisk.jsx` | Live NOAA weather & crosswind risk evaluation with benchmark airport chips & decoded METAR HUD |
| `RoutePlanner` | `src/components/RoutePlanner.jsx` | Multi-leg flight route builder with waypoint breadcrumbs, overall route risk banner, and leg breakdown cards |
| `AirportManager` | `src/components/AirportManager.jsx` | Searchable airport facility directory with Admin Create/Edit/Delete modals |
| `AircraftManager` | `src/components/AircraftManager.jsx` | Aircraft fleet performance profiles with crosswind limits and Admin CRUD modals |
| `AuthModal` | `src/components/AuthModal.jsx` | JWT authentication dialog with 1-click Quick Demo login shortcuts (`admin` & `user`) |
| `Navbar` | `src/components/Navbar.jsx` | Cockpit header with live Spring Boot backend heartbeat detector and active pilot badge |
| `Toast` | `src/components/Toast.jsx` | Global floating animated feedback notifications |

### 5.2 How to Launch the Full Application (Backend + Frontend)

#### Step 1: Start MySQL Database
```bash
# Ensure MySQL 8.x is running on localhost:3306 with database 'aviation_weather_db'
net start mysql80
```

#### Step 2: Start Spring Boot Backend (Port 8080)
```bash
cd C:\Users\patel\aviation-weather-engine
./mvnw spring-boot:run
```

#### Step 3: Start Vite React Frontend (Port 5173)
```bash
cd C:\Users\patel\aviation-weather-engine/frontend
npm run dev
```

Open your browser to `http://localhost:5173` to interact with the full Aviation Weather & Route Risk Engine.

---

### 5.3 Docker Multi-Container Deployment (Production)

The project includes production-ready Docker configuration for one-command deployment:

```bash
# From project root
docker-compose up -d --build
```

This launches three services:
- **mysql-db** (MySQL 8.0) on port 3306
- **backend** (Spring Boot 3) on port 8080
- **frontend** (Nginx + React SPA) on port 80

Access the application at `http://localhost` (Nginx proxies `/api` to backend).

**Docker Artifacts:**
| File | Purpose |
|---|---|
| `Dockerfile.backend` | Multi-stage Maven build → Temurin 17 JRE slim |
| `Dockerfile.frontend` | Node 20 build → Nginx Alpine reverse proxy |
| `frontend/nginx.conf` | Nginx config with `/api` proxy to backend |
| `docker-compose.yml` | Orchestration with healthchecks and volumes |

---

## Phase 6 — Aeronautical Physics Engine, Historical Dispatch Logs, Flight Briefing Generator & Docker Containerization

**Phase 6 delivers:**
1. **AeronauticalPhysicsCalculator** — Pressure Altitude, ISA Temp, Density Altitude, DA-adjusted runway length, wind roll adjustment, approach crab angle
2. **RunwayLengthCalculator (Enhanced)** — Physics-based `calculateWithPhysics()` method integrating DA + wind
3. **RiskResult Entity & DTOs** — New physics columns: `pressureAltitudeFt`, `densityAltitudeFt`, `isaDeviationC`, `adjustedRunwayRequiredFt`, `headwindKt`, `crabAngleDeg`
4. **History API** — `/api/risk/history` (paginated, ICAO filter) + `/api/risk/history/{id}`
5. **Frontend Components** — `FlightHistoryLog` (audit table with briefing modal), `FlightDispatchBriefing` (printable Go/No-Go release), updated `RunwayCompass` (crab angle), `RunwaySufficiencyBar` (DA/wind bars)
6. **Docker Multi-Container Stack** — MySQL + Spring Boot + Nginx/React

### 6.1 Core Physics Formulas (Implemented in `AeronauticalPhysicsCalculator.java`)

| Metric | Formula | Unit |
|---|---|---|
| **Pressure Altitude (PA)** | Elevation + (29.92 − Altimeter) × 1000 | ft |
| **ISA Standard Temp** | 15°C − 1.98°C × (Elevation / 1000) | °C |
| **Density Altitude (DA)** | PA + 118.8 × (OAT − ISA) | ft |
| **DA Runway Penalty** | Base × (1 + max(0, DA/1000) × 0.10) | ft |
| **Headwind Reduction** | Base × (1 − headwind × 0.011) | ft |
| **Tailwind Increase** | Base × (1 + tailwind × 0.050) | ft |
| **Approach Crab Angle** | arcsin(Crosswind / Vref) × 180/π | ° |

### 6.2 New API Endpoints

| Method | Endpoint | Auth | Description |
|---|---|---|---|
| `GET` | `/api/risk/history` | Public | Paginated flight evaluation history (optional `?icao=` filter) |
| `GET` | `/api/risk/history/{id}` | Public | Single evaluation with full physics metrics |

### 6.3 Frontend New Components

| Component | File Path | Purpose |
|---|---|---|
| `FlightHistoryLog` | `src/components/FlightHistoryLog.jsx` | Searchable audit table with DA, crosswind, runway status, "View Briefing" action |
| `FlightDispatchBriefing` | `src/components/FlightDispatchBriefing.jsx` | Printable Go/No-Go dispatch release with METAR, physics matrix, pilot sign-off |
| `RunwayCompass` (updated) | `src/components/RunwayCompass.jsx` | Added crab angle display, headwind/tailwind component breakdown |
| `RunwaySufficiencyBar` (updated) | `src/components/RunwaySufficiencyBar.jsx` | DA-adjusted required length bar, DA/ISA/wind parameter grid |
| `Navbar` (updated) | `src/components/Navbar.jsx` | Added "Dispatch History" tab with History icon |
| `SingleAirportRisk` (updated) | `src/components/SingleAirportRisk.jsx` | Physics metrics in status banner, "Generate Dispatch Release" button, passes physics props to child components |

### 6.4 Updated Summary

| Phase | Description | Tests / Artifacts | Status |
|---|---|---|---|
| **Phase 1** | Pure Java METAR Parser & Trigonometric Calculators | 45 JUnit 5 tests |  100% Passed |
| **Phase 2** | Spring Boot 3 + JPA Entities + MySQL Repositories | 12 SpringBootTest tests |  100% Passed |
| **Phase 3** | Service Layer, DTOs, REST Controllers, NOAA API | 19 Mockito & MockMvc tests |  100% Passed |
| **Phase 4** | Spring Security 6, JWT, RBAC & Method Security | 32 Security tests |  100% Passed |
| **Phase 5** | React Vite SPA + Tailwind CSS + Dynamic SVG HUD | Production build verified |  100% Verified |
| **Phase 6** | Aeronautical Physics, Dispatch Logs, Briefings, Docker | Production build verified |  100% Verified |

**Total Backend Automated Tests:** 108+ tests (0 failures, 0 errors)  
**Total Frontend Build:** Clean build via `npm run build` (<500ms)  
**Docker Stack:** 3 containers orchestrated via `docker-compose.yml`