# Spring Dependency Injection & Architecture Guide

**Project:** Aviation Weather Parser & Route Risk Engine  
**Topic:** College Syllabus — Inversion of Control (IoC), Dependency Injection (DI), and Layered Architecture

---

## 1. What is Inversion of Control (IoC)?

In traditional object-oriented programming, a class creates and controls its own dependencies:

```java
// TRADITIONAL (TIGHTLY COUPLED) — Anti-pattern in modern enterprise architecture
public class WeatherRiskService {
    private AirportRepository airportRepository;
    private MetarParser metarParser;

    public WeatherRiskService() {
        // The service controls the creation and lifecycle of its dependencies
        this.airportRepository = new AirportRepositoryImpl(); // Hardcoded implementation!
        this.metarParser = new MetarParser();
    }
}
```

**Problems with traditional control:**
1. **Tight Coupling:** `WeatherRiskService` is hardwired to a specific database implementation. You cannot swap it for an in-memory test double or a different database.
2. **Testing Nightmare:** Unit testing `WeatherRiskService` requires a live database connection because you cannot inject mock objects.
3. **Hidden Lifecycles:** Managing object lifecycles (singletons, connection pools, transaction boundaries) becomes the responsibility of every class rather than a centralized framework.

### The Inversion (IoC)
**Inversion of Control (IoC)** reverses this control flow. The class declares *what* it needs, but a centralized framework—the **Spring IoC Container (`ApplicationContext`)**—is responsible for creating, configuring, and assembling the objects (known as **Spring Beans**).

```
   Traditional:   WeatherRiskService  ────────> Creates ────────> AirportRepositoryImpl
   
   Inversion:     ApplicationContext  ────────> Injects ────────> WeatherRiskService
                          │
                          └───────────> Injects ────────> AirportRepository
```

---

## 2. Where Will Dependency Injection (DI) Apply in Phase 3?

In Phase 3, we introduce the **Service Layer** and **REST Controller Layer**. Here is the exact architectural blueprint showing where DI will be implemented:

```
[ HTTP Request: GET /api/weather/KATL/risk?aircraftId=1 ]
                         │
                         ▼
             ╔═══════════════════════╗
             ║ WeatherRiskController ║  <-- Spring Controller (@RestController)
             ╚═══════════╦═══════════╝
                         ║  (Constructor-Injected)
                         ▼
             ╔═══════════════════════╗
             ║   WeatherRiskService  ║  <-- Spring Service (@Service)
             ╚═══════════╦═══════════╝
                         ║  (Constructor-Injected Dependencies)
         ╔═══════════════╬════════════════╦════════════════════════╗
         ▼               ▼                ▼                        ▼
╔═════════════════╗ ╔═════════════╗ ╔═══════════════════╗ ╔═════════════════════╗
║AirportRepository║ ║WeatherRead- ║ ║AircraftProfile-   ║ ║  MetarParser /      ║
║ (Spring Data)   ║ ║ingRepository║ ║Repository         ║ ║ CrosswindCalculator ║
╚═════════════════╝ ╚═════════════╝ ╚═══════════════════╝ ╚═════════════════════╝
         │               │                │                        │
         └───────────────┴────────┬───────┴────────────────────────┘
                                  ▼
                         ╔═════════════════╗
                         ║ MySQL Database  ║
                         ╚═════════════════╝
```

### Exact Code Pattern for Phase 3 Services (Constructor Injection via Lombok):

```java
package com.weatherrisk.service;

import com.weatherrisk.repository.AirportRepository;
import com.weatherrisk.repository.WeatherReadingRepository;
import com.weatherrisk.repository.AircraftProfileRepository;
import com.weatherrisk.repository.RiskResultRepository;
import com.aviation.core.parser.MetarParser;
import com.aviation.core.calc.CrosswindCalculator;
import com.aviation.core.calc.RunwayLengthCalculator;
import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;

/**
 * WeatherRiskService demonstrating Constructor-Based Dependency Injection.
 *
 * HOW SPRING PERFORMS INJECTION HERE:
 * 1. The @Service annotation registers this class as a Spring Bean candidate.
 * 2. Lombok's @RequiredArgsConstructor generates a public constructor accepting
 *    all `private final` fields as arguments.
 * 3. In Spring 4.3+, when a class has a SINGLE constructor, Spring automatically
 *    resolves and injects all constructor parameters from the ApplicationContext
 *    WITHOUT needing an explicit @Autowired annotation!
 */
@Service
@RequiredArgsConstructor
public class WeatherRiskServiceImpl implements WeatherRiskService {

    // All dependencies are declared 'final' — guaranteed immutability
    private final AirportRepository airportRepository;
    private final WeatherReadingRepository weatherReadingRepository;
    private final AircraftProfileRepository aircraftProfileRepository;
    private final RiskResultRepository riskResultRepository;
    
    // Core Phase 1 pure Java components injected as Spring Beans
    private final MetarParser metarParser;
    private final CrosswindCalculator crosswindCalculator;
    private final RunwayLengthCalculator runwayLengthCalculator;

    // Generated constructor:
    // public WeatherRiskServiceImpl(
    //     AirportRepository airportRepository,
    //     WeatherReadingRepository weatherReadingRepository,
    //     ...
    // ) {
    //     this.airportRepository = airportRepository;
    //     ...
    // }
}
```

---

## 3. Constructor Injection vs. Field Injection: Why Constructor Injection Wins

| Comparison Dimension | Field Injection (`@Autowired private Repo repo;`) | Constructor Injection (`public Service(Repo repo)`) |
|---|---|---|
| **Immutability** | ❌ **Impossible.** Fields cannot be `final`; they can be reassigned after initialization. |  **Guaranteed.** Fields are declared `final`, making the bean thread-safe and immutable. |
| **Null Safety** | ❌ **Unsafe.** Objects can be instantiated via `new Service()` with `null` fields, resulting in runtime `NullPointerException`. |  **Guaranteed.** The Java compiler prevents instantiating the object without providing all required dependencies. |
| **Unit Testing** | ❌ **Painful.** Requires Spring Test Context, Mockito reflection runner (`@InjectMocks`), or reflection hacks (`ReflectionTestUtils.setField()`). |  **Effortless & Fast.** Pure POJO testing! You can instantiate `new WeatherRiskService(mockAirportRepo, mockParser)` in unit tests without starting Spring. |
| **Circular Dependencies** | ❌ **Hidden.** Spring resolves circular dependencies using multi-phase reflection injection, hiding architectural design flaws until runtime. |  **Detected Fast.** Circular dependencies cause application startup failure immediately, forcing clean architectural decoupling. |
| **Single Responsibility Principle (SRP)** | ❌ **Easy to abuse.** Adding 10+ `@Autowired` fields goes unnoticed because there is no constructor parameter list. |  **Visual smell.** A constructor with 8+ parameters immediately signals that the class is doing too much and should be split. |

---

## 4. How the Spring IoC Container Discovers & Manages Beans

1. **Class Scanning:** When `AviationWeatherApplication` launches, `@ComponentScan` searches all subpackages of `com.weatherrisk` and `com.aviation.core`.
2. **Metadata Registration:** For each `@Component`, `@Service`, `@Repository`, `@Controller`, or `@Configuration` class, Spring registers a `BeanDefinition` metadata object.
3. **Dependency Graph Construction:** Spring analyzes the constructors of all bean definitions to build a Directed Acyclic Graph (DAG) of dependencies.
4. **Instantiation & Wiring:** Spring instantiates beans in dependency order (e.g., `AirportRepository` is created before `WeatherRiskService`), passing dependencies into constructors.
5. **Post-Processing & Lifecycle:** Spring applies annotations like `@PostConstruct`, `@Transactional` proxies, and security interceptors before placing the bean into the active `ApplicationContext` singleton cache.

---

## 5. College Syllabus Layered Architecture Summary

```
┌─────────────────────────────────────────────────────────────┐
│ 1. Presentation / Controller Layer (@RestController)       │
│    - Handles HTTP requests/responses, path params, query    │
│    - Validates incoming DTOs via @Valid                     │
│    - NEVER exposes JPA Entity classes directly to clients   │
└──────────────────────────────┬──────────────────────────────┘
                               │ Calls (via DTOs)
                               ▼
┌─────────────────────────────────────────────────────────────┐
│ 2. Business Logic / Service Layer (@Service)                │
│    - Orchestrates transactions (@Transactional)             │
│    - Calls Phase 1 parsers and crosswind calculators        │
│    - Maps Entities <-> DTOs using dedicated mappers         │
└──────────────────────────────┬──────────────────────────────┘
                               │ Calls
                               ▼
┌─────────────────────────────────────────────────────────────┐
│ 3. Data Access / Repository Layer (@Repository)             │
│    - Spring Data JPA interfaces (JpaRepository<T, ID>)      │
│    - Derived query methods, JPQL, or native SQL queries     │
│    - Executes SQL against MySQL database                    │
└──────────────────────────────┬──────────────────────────────┘
                               │ Maps
                               ▼
┌─────────────────────────────────────────────────────────────┐
│ 4. Domain Model / Entity Layer (@Entity)                    │
│    - Relational mapping to MySQL tables                     │
│    - Bidirectional associations, cascade rules, lazy fetch  │
└─────────────────────────────────────────────────────────────┘
```
