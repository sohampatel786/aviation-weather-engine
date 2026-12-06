# AeroRisk — Step-by-Step From-Scratch Build Blueprint

If you want to build this application completely on your own from scratch, **do not try to build everything at once**. 

The secret to building complex software is building **from the inside out**:
> **Pure Math & Logic $\rightarrow$ Database Entities $\rightarrow$ REST APIs $\rightarrow$ Security $\rightarrow$ Frontend UI $\rightarrow$ Cockpit Visualizers $\rightarrow$ Docker**

---

## 🛠️ Phase 1: Pure Core Java Logic (Day 1)
*Goal: Write the math and parsing logic without any framework, database, or UI.*

1. **Create an empty Maven project** with Java 17 and JUnit 5.
2. **Write `MetarParser.java`:**
   - Use Java Regex to parse raw METAR weather strings (e.g. `VIDP 051200Z 27015G25KT 6000 32/20 Q1008`).
   - Extract: ICAO, Wind Direction (`270`), Wind Speed (`15`), Gusts (`25`), Temp (`32`), Pressure (`1008`).
3. **Write `CrosswindCalculator.java`:**
   - Input: Runway Heading & Wind Vector.
   - Math: Relative Angle $\theta = |\text{Heading} - \text{WindDir}|$.
   - Formulas: $\text{Crosswind} = \text{Speed} \times \sin(\theta)$, $\text{Headwind} = \text{Speed} \times \cos(\theta)$.
4. **Write `AeronauticalPhysicsCalculator.java`:**
   - Pressure Altitude: $\text{Elevation} + (29.92 - \text{Altimeter}) \times 1000$.
   - ISA Temperature: $15 - 1.98 \times (\text{Elevation} / 1000)$.
   - Density Altitude: $PA + 118.8 \times (\text{Actual Temp} - \text{ISA Temp})$.
   - Runway length penalty: Base length $\times (1 + \frac{DA}{1000} \times 0.10)$.
   - Crab Angle: $\arcsin(\frac{\text{Crosswind}}{V_{\text{approach}}})$.
5. **Write `GeodesicCalculator.java`:**
   - Implement Haversine formula for spherical distance between two GPS coordinates in Nautical Miles (NM).
6. **Write Unit Tests (JUnit 5):**
   - Test each formula with known test cases (Denver high altitude, calm day, crosswind limits).

---

## 🗄️ Phase 2: Database Entities & Spring Data JPA (Day 2)
*Goal: Set up Spring Boot and database persistence.*

1. **Add Spring Boot Dependencies in `pom.xml`:**
   - `spring-boot-starter-web`, `spring-boot-starter-data-jpa`, `mysql-connector-j`, `h2` (for tests), `lombok`.
2. **Create JPA Entities:**
   - `Airport.java` (id, icaoCode, name, latitude, longitude, elevationFt, runwayHeading, runwayLengthFt).
   - `AircraftProfile.java` (id, name, maxCrosswindKt, requiredRunwayLengthFt, cruiseSpeedKt, fuelFlowKgPerHour).
   - `WeatherReading.java` (id, airport_id, timestamp, rawMetar, tempC, windSpeedKt, etc.).
   - `RiskResult.java` (historical evaluation log: status, densityAltitude, crosswindKt, evaluatedAt).
   - `User.java` (id, username, passwordHash, role).
3. **Create JPA Repositories:**
   - `AirportRepository extends JpaRepository<Airport, Long>`
   - `AircraftProfileRepository extends JpaRepository<AircraftProfile, Long>`
4. **Create `DataInitializer.java`:**
   - Seed sample airports (VIDP, VABB, KATL, KJFK, KDEN) and sample aircraft (Cessna 172, Boeing 737-800).

---

## 🌐 Phase 3: Service Layer & Live NOAA API Integration (Day 3)
*Goal: Connect live weather to our physics engine and expose REST endpoints.*

1. **Create `NoaaWeatherService.java`:**
   - Use `RestTemplate` or `HttpClient` to call NOAA Aviation Weather API:
     `https://aviationweather.gov/api/data/metar?ids={icao}&format=raw`
   - Add a fallback to database history if NOAA is unreachable or offline.
2. **Create `WeatherRiskService.java`:**
   - Fetch Airport and AircraftProfile from database.
   - Fetch live METAR from `NoaaWeatherService`.
   - Pass weather into `MetarParser` $\rightarrow$ pass results into `AeronauticalPhysicsCalculator` & `CrosswindCalculator`.
   - Compare calculated crosswind vs. aircraft `maxCrosswindKt` $\rightarrow$ Return `SAFE`, `CAUTION`, or `DANGEROUS`.
   - Compare DA-adjusted required runway vs. available runway $\rightarrow$ Return `SUFFICIENT` or `INSUFFICIENT`.
   - Save evaluation to `RiskResult` table.
3. **Create `RouteRiskService.java`:**
   - For multi-leg routes: compute Great-Circle distances, winds aloft, FAA Annex 6 fuel reserves, and vertical profile waypoints (TOC, Cruise FL, TOD).
4. **Create REST Controllers:**
   - `WeatherRiskController.java` (`POST /api/risk/evaluate`, `GET /api/risk/history`).
   - `RouteRiskController.java` (`POST /api/route/evaluate`).
   - `AirportController.java` & `AircraftProfileController.java` (CRUD).

---

## 🔐 Phase 4: Security & JWT Authentication (Day 4)
*Goal: Add stateless token-based authentication and Role-Based Access Control (RBAC).*

1. **Add `spring-boot-starter-security` and `jjwt-api` to `pom.xml`.**
2. **Implement `JwtUtils.java`:**
   - Method to generate HMAC-SHA256 tokens from username and roles.
   - Method to validate token signatures and parse claims.
3. **Implement `AuthTokenFilter.java` (OncePerRequestFilter):**
   - Intercepts incoming requests, reads `Authorization: Bearer <token>`, validates token, and sets user details in `SecurityContextHolder`.
4. **Configure `SecurityConfig.java`:**
   - Disable CSRF & configure `SessionCreationPolicy.STATELESS`.
   - Allow public access to `/api/auth/**`, `/api/risk/**`, `/api/route/**`.
   - Require `ROLE_ADMIN` for airport/aircraft modification endpoints.

---

## 💻 Phase 5: React Frontend & Cockpit Dashboard (Day 5)
*Goal: Build the responsive user interface.*

1. **Scaffold React Project:**
   - `npm create vite@latest frontend -- --template react`
   - `npm install tailwindcss @tailwindcss/vite axios lucide-react`
2. **Set up API Client (`apiClient.js`):**
   - Axios instance with baseURL `/api`.
   - Request interceptor attaching `Authorization: Bearer <token>` from `localStorage`.
3. **Create `AuthContext.jsx`:**
   - Store user state, JWT token, login, logout, and quick 1-click demo login buttons.
4. **Build Core Dashboard Components:**
   - `SingleAirportRisk.jsx`: Airport selector + Aircraft selector + "Evaluate" button + Decoded METAR HUD.
   - `RoutePlanner.jsx`: Multi-leg waypoint chips (e.g. `VIDP -> VABB -> VOBL`) + Evaluate button.
   - `FlightHistoryLog.jsx`: Table of historical dispatch evaluations.

---

## 🎨 Phase 6: Cockpit Visualizers & Tactical Tools (Day 6)
*Goal: Build the standout visual features.*

1. **Build `RunwayCompass.jsx` (Interactive 360° SVG Compass Rose):**
   - Outer SVG circle with degree tick marks ($0^\circ$ to $360^\circ$).
   - Inner runway rectangle oriented to runway heading via SVG `transform="rotate(heading)"`.
   - Dynamic wind arrow pointing from wind direction with color-coded crosswind arc.
2. **Build `VerticalFlightProfile.jsx` (Altitude & Terrain Cross-Section):**
   - SVG coordinate system ($X = \text{Distance NM}$, $Y = \text{Altitude FT}$).
   - Plot flight path line: Departure $\rightarrow$ Top of Climb $\rightarrow$ Cruise FL $\rightarrow$ Top of Descent $\rightarrow$ Arrival.
   - Plot ground terrain gradient and $0^\circ\text{C}$ Freezing Level isotherm line.
3. **Build `TacticalAeroMap.jsx` (Leaflet Map):**
   - `npm install leaflet react-leaflet`
   - Dark CARTO tiles + 100/250 NM tactical range rings around active airport.
4. **Add Cockpit Audio Alerts (`cockpitAudio.js`):**
   - Use browser Web Audio API (`AudioContext`) to generate synthetic GPWS beeps and warning tones without external MP3 files.
5. **Add 1-Click PDF Release (`pdfGenerator.js`):**
   - `npm install jspdf jspdf-autotable` to format FAA Go/No-Go dispatch release documents.

---

## 🐳 Phase 7: Docker Multi-Stage Containerization (Day 7)
*Goal: Package the entire application so it runs anywhere with one command.*

1. **`Dockerfile.backend` (Multi-stage Java build):**
   - Stage 1: `maven:3.9-eclipse-temurin-17` builds `mvn clean package -DskipTests`.
   - Stage 2: `eclipse-temurin:17-jre-alpine` runs `java -jar app.jar`.
2. **`Dockerfile.frontend` (Multi-stage React build):**
   - Stage 1: `node:20-alpine` runs `npm run build`.
   - Stage 2: `nginx:alpine` copies `dist/` and `nginx.conf` (proxies `/api` to backend).
3. **`docker-compose.yml`:**
   - 3 services: `mysql-db` (port 3306), `backend` (port 8080), `frontend` (port 80).
   - Health checks and network linking.

---

## 💡 Summary: The 3 Core Principles to Keep in Mind
1. **Always test your math first:** If your physics formulas work in isolation with JUnit tests, the rest of the app is just wiring up APIs and UI.
2. **Keep the frontend lightweight:** Let the backend Spring Boot handle the heavy math; let React focus on rendering interactive SVGs and responsive HUD components.
3. **Use realistic dummy data early:** Seed real airports (Delhi, Mumbai, Atlanta, Denver) and real aircraft (Cessna 172, Boeing 737) so you can test realistic calculations right from Day 1.
