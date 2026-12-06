# AeroRisk — Complete Logic, Architecture & Tech Stack Interview Explainer

This document prepares you for **any interview question** about the project. Everything is explained in plain, simple English with the rationale behind every equation, architectural decision, and technology choice.

---

## 1. 30-Second Elevator Pitch (What is this app?)

> *"AeroRisk is a full-stack flight operations platform that helps pilots and dispatchers make Go / No-Go safety decisions before takeoff. It fetches real-time weather (METAR) from NOAA, calculates atmospheric physics (like how hot weather or high altitude makes the air thin and extends required runway length), breaks down crosswind components using trigonometry, computes statutory FAA/ICAO fuel reserves, and maps out multi-leg flight corridors on an interactive tactical radar map."*

---

## 2. Core Physics & Business Logic (How does the math work?)

You don't need a degree in physics — here are the 6 core formulas broken down simply:

### A. METAR Weather Decoding
* **What is METAR?** It's the standard global text format used by airports every hour (e.g., `VIDP 051200Z 27015KT 6000 FEW030 32/20 Q1008`).
* **Our Logic:** Regex parsing extracts:
  * Wind: Direction (`270°`), Speed (`15 KT`), Gusts (`25 KT`)
  * Altimeter / Pressure: `Q1008` (hPa) or `A2992` (inHg)
  * Temperature & Dewpoint: `32°C / 20°C`
  * Flight Category: Ceiling and visibility determine VFR (Visual Flight Rules), MVFR, IFR, or LIFR (Low IFR).

### B. Crosswind & Headwind Breakdown (Trigonometry)
* **The Problem:** Runways are fixed strips (e.g. Heading `280°`), but wind blows from any angle (e.g. `240°`).
* **The Math:**
  * Relative Wind Angle $\theta = |\text{Runway Heading} - \text{Wind Direction}| = |280 - 240| = 40^\circ$
  * **Crosswind Component:** $V_{\text{wind}} \times \sin(\theta)$ — pushes the aircraft sideways. If crosswind exceeds the aircraft limit (e.g. 15 KT for Cessna 172), it's **DANGEROUS**.
  * **Headwind Component:** $V_{\text{wind}} \times \cos(\theta)$ — blows straight into the nose (helps takeoff/landing roll) or tailwind (dangerous, lengthens roll).
  * **Approach Crab Angle:** $\arcsin(\frac{\text{Crosswind}}{V_{\text{approach}}})$ — the angle the pilot must point the nose into the wind during final approach to fly straight.

### C. Pressure Altitude ($PA$) & Density Altitude ($DA$)
* **The Problem:** Airplanes fly on air molecules over the wings. On hot days or high elevation airports (Denver, Leh, Mexico City), air expands and becomes thin. The aircraft "feels" like it is at a much higher altitude.
* **The Math:**
  1. **Pressure Altitude:** $\text{Elevation} + (29.92 - \text{Altimeter}) \times 1000\text{ ft}$
  2. **ISA Standard Temperature:** $15^\circ\text{C} - 1.98^\circ\text{C} \times (\frac{\text{Elevation}}{1000})$
  3. **Density Altitude:** $PA + 118.8 \times (\text{Actual Temp} - \text{ISA Temp})$
* **Why it matters:** High Density Altitude ($>3000\text{ ft}$) means less engine thrust and less lift $\rightarrow$ longer ground roll needed.

### D. Runway Sufficiency & Performance Penalty
* **Standard day:** Aircraft needs base runway length (e.g. 5,000 ft).
* **High DA penalty:** $+10\%$ distance per $1,000\text{ ft}$ of Density Altitude.
* **Wind adjustment:** Headwind reduces distance by $-1.1\%/\text{kt}$; Tailwind increases distance by $+5.0\%/\text{kt}$.
* **Decision:** If $\text{Adjusted Required Length} > \text{Available Runway Length}$, status is **INSUFFICIENT (NO-GO)**.

### E. Great-Circle Geodesic Navigation (Haversine Formula)
* **The Problem:** The Earth is a curved sphere, so straight lines on a 2D flat map distort distance.
* **The Math:** Haversine formula calculates spherical distance between $(\text{Lat}_1, \text{Lon}_1)$ and $(\text{Lat}_2, \text{Lon}_2)$ in Nautical Miles (NM) and initial True Track bearing ($000^\circ - 360^\circ$).

### F. FAA / ICAO Annex 6 Mandatory Fuel Plan
* **Taxi Fuel:** Fixed ground operations allowance (200 kg for jet, 15 kg for GA).
* **Climb Fuel:** Extra high-thrust burn for time-to-climb.
* **Cruise Trip Fuel:** $\text{Flight Time (hrs)} \times \text{Fuel Flow Rate (kg/hr)}$.
* **Contingency:** $5\%$ safety buffer on trip fuel.
* **45-Min Mandatory IFR Reserve:** Statutory fuel required to hold in the air.
* **Total Minimum Ramp Fuel:** $\text{Taxi} + \text{Trip} + \text{Climb} + \text{Contingency} + \text{Reserve}$.

---

## 3. Technology Choices (WHY we used what we used)

| Technology | Why We Chose It | What We Did NOT Choose & Why |
| :--- | :--- | :--- |
| **Java 17 & Spring Boot 3.2.5** | High-performance, strongly typed, enterprise standard for mission-critical calculations where precision matters. Spring Boot provides dependency injection, validation, and REST scaffolding. | **Node.js/Express or Python/Flask:** Python is slower for concurrent multi-point calculation loops; Node lacks compile-time type safety out of the box. |
| **React 19 + Vite** | Instant sub-millisecond hot module reload, component-driven UI for real-time reactive gauges and SVG compasses. | **Thymeleaf / JSP (Server-Side Rendering):** SSR reloads the whole page on every button click. A cockpit HUD requires instant client-side updates, audio cues, and dynamic SVG rotation without page refreshes. |
| **Tailwind CSS v4** | Rapid utility-first styling with custom dark-matter cockpit theme (HUD greens, ambers, reds, cyans) with zero runtime CSS overhead. | **Bootstrap / Material UI:** Too generic, heavy stylesheet bundle, and hard to customize into a dark tactical cockpit HUD. |
| **Stateless JWT + Spring Security** | Stateless authentication: server does not need memory-heavy HTTP session state; tokens are cryptographically signed with HMAC-SHA256 and verified on every request header (`Authorization: Bearer <token>`). | **Session Cookies:** Difficult to scale across multiple container replicas and prone to CSRF vulnerabilities in REST APIs. |
| **Leaflet & OpenStreetMap** | Lightweight (40KB), zero-cost, open-source geospatial tile mapping with CARTO Dark Matter styling and tactical SVG range rings. | **Google Maps API:** Requires paid billing accounts, heavy JavaScript overhead, and proprietary licensing. |
| **MySQL 8.0 + In-Memory H2** | MySQL handles persistent relational tables (Airports, Aircraft Profiles, Dispatch Logs). In-memory H2 allows the entire test suite (168 tests) to run in seconds with zero database setup. | **MongoDB / NoSQL:** Airport facilities and aircraft limitation models are strictly relational and benefit from ACID foreign keys. |
| **Docker & Docker Compose** | Multi-stage builds produce tiny production images: Maven compiles to JAR $\rightarrow$ Alpine JRE runs it; Node builds Vite bundle $\rightarrow$ Alpine Nginx serves static files and proxies `/api`. | **Manual VM / Bare-metal deploy:** Docker guarantees the app runs identically on Windows, Mac, Linux, and Cloud VMs. |

---

## 4. Top 10 Technical Interview Questions & Exact Answers

### Q1: "Why did you build the backend in Spring Boot instead of Node or Python?"
**Your Answer:**
> *"Aviation calculations require strict type safety and high numeric reliability. Java 17 records and strong typing prevent runtime type-coercion bugs. Spring Boot 3 also gives us enterprise-grade connection pooling (HikariCP), Spring Data JPA for structured airport/fleet relations, and stateless Spring Security with JWT filters."*

### Q2: "How does the live weather ingestion work if NOAA is down?"
**Your Answer:**
> *"We use a resilient fallback pattern in `WeatherRiskService`. First, we attempt to fetch live raw METAR strings from the NOAA Aviation Weather API over HTTP with a strict timeout. If NOAA is unreachable, offline, or returns an error, the system automatically falls back to historical database observations or a deterministic weather model so flight dispatch calculations never crash."*

### Q3: "Explain how you calculate the 360° Runway Compass in React."
**Your Answer:**
> *"The `RunwayCompass` component is a pure SVG vector graphic. We calculate the relative wind angle by subtracting the runway magnetic heading from the wind direction. We use SVG `transform: rotate(...)` to orient the runway strip, and trigonometric sine/cosine functions to compute the exact crosswind and headwind vectors in real time."*

### Q4: "What is Density Altitude and why is it important in your app?"
**Your Answer:**
> *"Density Altitude is pressure altitude corrected for non-standard temperature. In hot weather or high altitudes, air density decreases, meaning wings produce less lift and engines produce less thrust. Our app calculates Density Altitude and applies a standard aeronautical penalty of +10% required runway length per 1,000 ft of Density Altitude."*

### Q5: "How does your JWT authentication work?"
**Your Answer:**
> *"We use a stateless JWT filter (`AuthTokenFilter`). When a user logs in, Spring Security authenticates their credentials against the BCrypt password hash in the database. `JwtUtils` signs an HMAC-SHA256 token containing their username and roles. On every subsequent API request, the React frontend passes this token in the `Authorization: Bearer` header, where our filter validates the cryptographic signature and populates the `SecurityContext`."*

### Q6: "Why did you use Leaflet instead of Google Maps for the tactical map?"
**Your Answer:**
> *"Leaflet is open-source, lightweight (~40KB), and doesn't require third-party billing keys. We combined Leaflet with CARTO Dark Matter night navigation tiles and custom SVG radar markers to match the cockpit HUD aesthetic while rendering great-circle routes and range rings efficiently."*

### Q7: "How is the Vertical Route Profile rendered?"
**Your Answer:**
> *"In `VerticalFlightProfile.jsx`, we calculate waypoints along the route: Departure $\rightarrow$ Top of Climb (TOC) $\rightarrow$ Cruise Flight Level $\rightarrow$ Top of Descent (TOD) $\rightarrow$ Arrival. We map distance onto the X-axis and altitude/terrain onto the Y-axis inside an SVG coordinate space, plotting the flight trajectory curve, ground terrain elevation gradient, and the 0°C freezing level isotherm to highlight icing hazard zones."*

### Q8: "How do you calculate flight route distance?"
**Your Answer:**
> *"We implement the Haversine Great-Circle formula in `GeodesicCalculator.java`. It computes the shortest distance over the Earth's spherical surface between two latitude/longitude coordinates in Nautical Miles, and computes the initial forward track bearing angle."*

### Q9: "How did you test the application?"
**Your Answer:**
> *"We have 168 automated tests covering 100% of our core physics formulas, entities, and controllers. We use JUnit 5 parameterized tests for edge cases (extreme heat, calm winds, hurricane gusts), MockMvc for REST controller validation, Mockito for service isolation, and an in-memory H2 database for integration tests."*

### Q10: "How is the project deployed?"
**Your Answer:**
> *"We use a multi-container Docker Compose architecture: MySQL 8.0 for data persistence, a Spring Boot backend built on Eclipse Temurin 17 Alpine JRE, and an Nginx Alpine container serving the React SPA bundle while acting as a reverse proxy for `/api` requests."*

---

## 5. Cheat-Sheet Summary: Keywords to Remember

* **METAR:** Global standard airport weather report format.
* **Density Altitude (DA):** Pressure altitude corrected for temperature (thin air on hot days).
* **Crosswind Limit:** Maximum lateral wind an aircraft can handle safely on landing.
* **Crab Angle:** The angle pilots steer the nose into the wind to fly straight.
* **Haversine Formula:** Spherical geometry formula for great-circle flight distance.
* **FAA Annex 6 Fuel Plan:** Taxi + Trip + Climb + 5% Contingency + 45-min IFR Reserve.
* **Stateless JWT:** Token-based security without server-side session memory.
* **Docker Multi-Stage:** Compiles inside Docker and extracts only the lean runtime image.
