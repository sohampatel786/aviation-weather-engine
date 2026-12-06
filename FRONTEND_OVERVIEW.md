# Frontend Overview (React 19 + Vite + Tailwind CSS)

## Project Structure

```
frontend/src/
├── main.jsx                 # App entry point
├── App.jsx                  # Root layout + tab routing
├── index.css                # Tailwind + aviation theme tokens
├── api/                     # API layer (Axios wrappers)
│   ├── apiClient.js         # Base Axios instance + interceptors
│   ├── authApi.js           # Login / register / me
│   ├── airportApi.js        # Airport CRUD
│   ├── aircraftApi.js       # Aircraft CRUD
│   ├── riskApi.js           # Single airport risk evaluation
│   └── routeApi.js          # Multi-leg route evaluation
├── context/
│   └── AuthContext.jsx      # Global auth state (JWT + user)
└── components/              # React UI components
    ├── Toast.jsx            # Notification system
    ├── Navbar.jsx           # Top cockpit navigation bar
    ├── AuthModal.jsx        # Login / register modal
    ├── MetarDecoderCard.jsx # Decoded METAR display
    ├── RunwayCompass.jsx    # SVG compass + wind vectors
    ├── RunwaySufficiencyBar.jsx # Visual runway gauge
    ├── SingleAirportRisk.jsx # Main weather HUD tab
    ├── RoutePlanner.jsx     # Multi-leg route builder
    ├── FlightHistoryLog.jsx # Historical evaluations table
    ├── FlightDispatchBriefing.jsx # Printable dispatch release
    ├── AirportManager.jsx   # Airport CRUD UI (Admin)
    └── AircraftManager.jsx  # Fleet registry UI (Admin)
```

---

## Key Components

### 1. **SingleAirportRisk** - Main HUD
- Airport selector (quick chips + custom ICAO input)
- Aircraft profile dropdown
- Real-time NOAA METAR fetch + evaluation
- Displays: Status banner, Compass, Runway bar, METAR card
- "Dispatch Briefing" button → printable PDF release

### 2. **RoutePlanner** - Multi-Leg Flight Planning
- Visual waypoint builder (drag-to-reorder not implemented, but add/remove works)
- Aircraft assignment
- Evaluates all legs in parallel
- Results: Overall route status + per-leg cards with crosswind/runway status

### 3. **FlightHistoryLog** - Audit Trail
- Paginated table of all past evaluations
- ICAO filter
- "Briefing" button per row → reopens dispatch briefing modal

### 4. **RunwayCompass** - SVG Visualization
- 360° compass rose with degree marks
- Runway rectangle rotated to magnetic heading
- Wind vector arrow from wind direction
- Math panel: relative angle, crosswind, headwind/tailwind, crab angle

### 5. **RunwaySufficiencyBar** - Visual Gauge
- Color-coded bar: base required (gray) + DA/wind adjusted (color)
- Safety margin % with exact feet
- Physics parameters: Density Altitude, ISA deviation, wind component

### 6. **MetarDecoderCard** - Decoded METAR
- Flight category badge (VFR/MVFR/IFR/LIFR)
- Wind, visibility, temp/dew, altimeter
- Cloud layers with cover/base
- Data source indicator (Live NOAA vs Historical)

### 7. **FlightDispatchBriefing** - Official Release
- Print-ready layout (CSS `@media print`)
- Go/No-Go decision stamp
- Physics matrix table
- Crosswind & runway analysis boxes
- Rationale text
- Pilot/Dispatcher signature lines

### 8. **AirportManager** / **AircraftManager** - Admin CRUD
- Searchable table with edit/delete actions
- Modal forms for create/edit
- Role-gated (only visible/usable by ADMIN)

---

## Theme System (in `index.css`)

### CSS Custom Properties
```css
@theme {
  --color-bg: #0b1220;           /* Main background */
  --color-bg-elevated: #111a2e;  /* Cards */
  --color-bg-card: #151f35;      /* Elevated cards */

  --color-hud-green: #00ff88;    /* SAFE */
  --color-hud-amber: #ffb800;    /* CAUTION */
  --color-hud-red: #ff4444;      /* DANGEROUS */
  --color-hud-cyan: #00d4ff;     /* INFO / Accents */

  --font-sans: 'Inter', sans-serif;
  --font-mono: 'JetBrains Mono', monospace;
}
```

### Utility Classes
- `.glass` / `.glass-strong` - Frosted glass panels
- `.hud-glow-green/amber/red/cyan` - Neon glow effects
- `.text-hud-*`, `.bg-hud-*`, `.border-hud-*` - Semantic colors

---

## Authentication Flow

```
AuthContext (Provider)
  ├─ State: user, token, loading, authError
  ├─ Methods: login(), register(), quickDemoLogin(), logout()
  └─ Persists JWT to localStorage on login
```

**Quick Demo Buttons** (Navbar + Modal):
- Admin: `admin` / `admin123`
- Pilot: `user` / `password123`

---

## API Layer Pattern

```javascript
// apiClient.js - Base instance with interceptors
const apiClient = axios.create({ baseURL: '/api', timeout: 15000 });
// Auto-attaches JWT from localStorage
// Handles 401 responses gracefully

// Each api/*.js exports simple async functions
export const riskApi = {
  evaluatePost: async (icao, aircraftId) => 
    (await apiClient.post('/risk/evaluate', { icaoCode: icao, aircraftProfileId: aircraftId })).data,
  getHistory: async (icao, page, size) => 
    (await apiClient.get('/risk/history', { params: { icao, page, size } })).data,
};
```

---

## State Management

- **React built-in** (`useState`, `useEffect`, `useContext`)
- **No Redux/Zustand** - Context + local state sufficient for this scope
- **AuthContext** - Global user/session
- **ToastContext** - Global notifications

---

## Common Customizations

### Add New Quick Airport Chip
Edit `SingleAirportRisk.jsx`:
```javascript
const QUICK_AIRPORTS = ['VIDP', 'VABB', 'VOBL', 'VOMM', 'VOHS', 'VECC', 'KJFK', 'KLAX'];
```

### Change Color Theme
Edit `index.css` → `@theme` block:
```css
--color-hud-green: #00ff88;  // Change SAFE color
--color-hud-amber: #ffb800;  // Change CAUTION color
--color-hud-red: #ff4444;    // Change DANGEROUS color
```

### Add New Aircraft Category Badge
Edit `AircraftManager.jsx` → `getCat()`:
```javascript
const getCat = (a) => {
  if (a.maxCrosswindKt >= 30) return { label: 'AIRLINER', color: 'bg-blue-500/20...' };
  if (a.maxCrosswindKt >= 20) return { label: 'TURBOPROP', color: 'bg-cyan-500/20...' };
  return { label: 'GA / TRAINER', color: 'bg-emerald-500/20...' };
};
```

### Modify METAR Flight Category Logic
Edit `MetarDecoderCard.jsx` → `getFlightCategory()`:
```javascript
if (ceilingFt > 3000 && vis > 5) return { cat: 'VFR', color: 'text-emerald-400', ... };
if (ceilingFt >= 1000 && vis >= 3) return { cat: 'MVFR', color: 'text-cyan-400', ... };
// ... etc
```

### Change Physics Constants (affects backend too!)
Edit `src/main/java/com/aviation/core/calc/AeronauticalPhysicsCalculator.java`

---

## Run Commands

```bash
# Development (with hot reload)
cd frontend
npm run dev       # Starts on http://localhost:5173

# Production build
npm run build     # Outputs to frontend/dist/

# Lint check
npm run lint

# Preview production build locally
npm run preview
```

---

## Docker

```bash
# Full stack
docker-compose up --build

# Frontend only (nginx)
docker build -f Dockerfile.frontend -t aviation-frontend .
docker run -p 80:80 aviation-frontend
```

---

## File Quick Reference

| To Modify | Edit This File |
|-----------|----------------|
| Add API endpoint | `api/riskApi.js` or `api/routeApi.js` |
| Change authentication | `context/AuthContext.jsx` |
| Add notification type | `components/Toast.jsx` |
| Modify nav tabs | `components/Navbar.jsx` + `App.jsx` |
| Change METAR parsing display | `components/MetarDecoderCard.jsx` |
| Adjust compass math | `components/RunwayCompass.jsx` |
| Change runway bar visual | `components/RunwaySufficiencyBar.jsx` |
| Add columns to history table | `components/FlightHistoryLog.jsx` |
| Modify dispatch PDF layout | `components/FlightDispatchBriefing.jsx` |
| Airport form fields | `components/AirportManager.jsx` |
| Aircraft form fields | `components/AircraftManager.jsx` |
| Theme colors | `index.css` → `@theme` block |
| Global styles | `index.css` → `@layer base/utilities` |