# Backend Overview (Spring Boot 3.2.5)

## Project Structure

```
src/main/java/com/
â”œâ”€â”€ aviation/core/          # Pure Java domain logic (Phase 1)
â”‚   â”œâ”€â”€ model/              # Data objects (POJOs)
â”‚   â””â”€â”€ calc/               # Physics & math calculators
â””â”€â”€ weatherrisk/            # Spring Boot enterprise layer (Phase 2-6)
    â”œâ”€â”€ entity/             # JPA entities (database tables)
    â”œâ”€â”€ repository/         # Spring Data JPA repositories
    â”œâ”€â”€ service/            # Business logic services
    â”œâ”€â”€ controller/         # REST API endpoints
    â”œâ”€â”€ dto/                # Data transfer objects (API contracts)
    â”œâ”€â”€ mapper/             # Entity â†” DTO converters
    â”œâ”€â”€ config/             # Spring configuration classes
    â”œâ”€â”€ security/           # JWT authentication & authorization
    â””â”€â”€ init/               # Database seeders
```

---

## Core Domain Layer (`com.aviation.core`)

### Models (Data Classes)
| File | Purpose |
|------|---------|
| `MetarData.java` | Parsed METAR weather: wind, temp, visibility, clouds, altimeter |
| `CrosswindResult.java` | Crosswind/headwind components + risk status + reasoning |
| `RunwaySufficiencyResult.java` | Runway analysis: required vs available + margin + status |
| `RiskStatus.java` | Enum: SAFE, CAUTION, DANGEROUS |

### Calculators (Pure Math - No Spring Dependencies)
| File | What It Does |
|------|--------------|
| `MetarParser.java` | Parses raw METAR string â†’ `MetarData` object |
| `CrosswindCalculator.java` | Computes crosswind/headwind using trigonometry |
| `RunwayLengthCalculator.java` | Basic + physics-adjusted runway analysis |
| `AeronauticalPhysicsCalculator.java` | Pressure/Density Altitude, ISA deviation, crab angle |

**Key Formulas:**
- Crosswind = WindSpeed Ã— sin(relativeAngle)
- Headwind = WindSpeed Ã— cos(relativeAngle)
- Pressure Altitude = Elevation + (29.92 - Altimeter) Ã— 1000
- Density Altitude = Pressure Altitude + 118.8 Ã— (OAT - ISA_Temp)
- Crab Angle = arcsin(Crosswind / ApproachSpeed)

---

## Enterprise Layer (`com.weatherrisk`)

### Entities (Database Tables)
| Entity | Table | Description |
|--------|-------|-------------|
| `Airport` | `airports` | ICAO code, name, elevation, runway heading/length |
| `AircraftProfile` | `aircraft_profiles` | Performance limits: max crosswind, min visibility, required runway |
| `WeatherReading` | `weather_readings` | METAR snapshots linked to airport |
| `RiskResult` | `risk_results` | Full evaluation record with physics metrics |
| `User` | `users` | Authentication (username, bcrypt password, role) |

### Repositories (Auto-Generated Queries)
```java
// Example - AirportRepository
interface AirportRepository extends JpaRepository<Airport, Long> {
    Optional<Airport> findByIcaoCode(String icaoCode);
    boolean existsByIcaoCode(String icaoCode);
}
```

### Services (Business Logic)
| Service | Responsibility |
|---------|---------------|
| `NoaaWeatherService` | Fetches live METAR from NOAA API |
| `WeatherRiskService` | Orchestrates: METAR â†’ Physics â†’ Risk â†’ Save to DB |
| `RouteRiskService` | Multi-airport route evaluation |
| `AirportService` / `AircraftProfileService` | CRUD for master data |
| `UserDetailsServiceImpl` | Spring Security user lookup |

### Controllers (REST Endpoints)
| Controller | Base Path | Key Endpoints |
|------------|-----------|---------------|
| `AuthController` | `/api/auth` | `POST /login`, `POST /register`, `GET /me` |
| `AirportController` | `/api/airports` | `GET`, `GET /{id}`, `POST`, `PUT`, `DELETE` (Admin) |
| `AircraftProfileController` | `/api/aircraft` | Same CRUD pattern |
| `WeatherRiskController` | `/api/risk` | `POST /evaluate`, `GET /evaluate/{icao}`, `GET /history` |
| `RouteRiskController` | `/api/route` | `POST /evaluate` (multi-leg) |

### DTOs (API Contracts)
- `RiskEvaluationRequestDTO` â†’ `{ icaoCode, aircraftProfileId }`
- `RiskEvaluationResponseDTO` â†’ Full result with physics metrics
- `RouteRiskRequestDTO` â†’ `{ icaoCodes[], aircraftProfileId }`
- `RouteRiskResponseDTO` â†’ Overall + per-leg breakdowns

---

## Security (JWT + RBAC)

### Config: `SecurityConfig.java`
- Stateless sessions (no cookies)
- JWT filter before Spring's auth filter
- Public endpoints: `/api/auth/**`, `GET /api/airports/**`, `GET /api/risk/**`
- Method-level: `@PreAuthorize("hasRole('ADMIN')")`

### JWT Utility: `JwtUtils.java`
- HS256 signing with 256-bit secret
- 24-hour expiration
- Token parsing & validation

### Filter: `AuthTokenFilter.java`
- Extracts `Authorization: Bearer <token>` header
- Validates token, loads UserDetails, sets SecurityContext

---

## Database Seeders

### `DataInitializer.java` (Runs on startup)
- 7 US benchmark airports (KATL, KJFK, KORD, KDEN, KSFO, KLAS, KSEA)
- 3 aircraft profiles (Cessna 172, Piper Archer, Boeing 737-800)
- 2 users: `admin/admin123` (ADMIN), `user/password123` (USER)

### `IndianAirportDataInitializer.java` (Runs after)
- 120+ Indian airports across all 4 FIRs
- Major: VIDP (Delhi), VABB (Mumbai), VOBL (Bangalore), VOMM (Chennai), VECC (Kolkata), VOHS (Hyderabad)
- Regional: 30+ UDAN scheme airports
- High-altitude: VILP (Leh 10,682 ft), VEPY (Pakyong 4,593 ft)
- Islands: VOPB (Port Blair), VOCX (Agatti)

---

## Configuration

### `application.properties` Key Settings
```properties
# Database
spring.datasource.url=jdbc:mysql://localhost:3306/aviation_weather_db
spring.datasource.username=root
spring.datasource.password=your_mysql_password
spring.jpa.hibernate.ddl-auto=update

# JWT
jwt.secret=404E635266556A586E3272357538782F413F4428472B4B6250645367566B5970
jwt.expiration=86400000
```

---

## How to Run Backend

### Prerequisites
- Java 17+
- MySQL 8.0+ running on port 3306
- Database `aviation_weather_db` (auto-created)

### Start
```powershell
# Windows PowerShell
.\mvnw.cmd spring-boot:run

# Linux/Mac/Git Bash
./mvnw spring-boot:run
```

### Verify
- API: `http://localhost:8080/api/airports`
- Health: `http://localhost:8080/actuator/health`
- Swagger (if enabled): `http://localhost:8080/swagger-ui.html`

---

## Common Customizations

### Add New Aircraft Profile
```java
// Via API (Admin only)
POST /api/aircraft
{
  "name": "Airbus A320neo",
  "maxCrosswindKt": 38,
  "minVisibilitySm": 0.5,
  "requiredRunwayLengthFt": 6000
}
```

### Add Custom Airport
```java
POST /api/airports
{
  "icaoCode": "KXYZ",
  "name": "Custom Airport",
  "elevationFt": 500.0,
  "runwayHeading": 180,
  "runwayLengthFt": 8000.0
}
```

### Modify Physics Constants
Edit `AeronauticalPhysicsCalculator.java`:
```java
private static final double DA_TAKEOFF_PENALTY_PER_1000FT = 0.10;  // 10% per 1000ft DA
private static final double HEADWIND_REDUCTION_PER_KT = 0.011;    // 1.1% per kt headwind
private static final double TAILWIND_INCREASE_PER_KT = 0.050;     // 5% per kt tailwind
```

### Change Crosswind Thresholds
Edit `CrosswindCalculator.java`:
```java
private RiskStatus determineStatus(double crosswind, int maxLimit) {
    if (crosswind > maxLimit) return RiskStatus.DANGEROUS;
    else if (crosswind > maxLimit * 0.6) return RiskStatus.CAUTION;  // 60% threshold
    else return RiskStatus.SAFE;
}
```

---

## Testing

```bash
# Run all 153 tests
./mvnw test

# Run specific test class
./mvnw test -Dtest=CrosswindCalculatorTest
./mvnw test -Dtest=WeatherRiskServiceTest
```

---

## Docker

```bash
# Build & run full stack (MySQL + Backend + Frontend)
docker-compose up --build

# Backend only
docker build -f Dockerfile.backend -t aviation-backend .
docker run -p 8080:8080 aviation-backend
```