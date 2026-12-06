import React, { useEffect, useState } from 'react';
import { MapContainer, TileLayer, Marker, Popup, Polyline, Circle, useMap } from 'react-leaflet';
import L from 'leaflet';
import 'leaflet/dist/leaflet.css';
import { Plane, Compass, Navigation, Radio, ShieldCheck, AlertTriangle, ShieldAlert, ArrowUpRight } from 'lucide-react';
import { cockpitAudio } from '../utils/cockpitAudio';

// Fix default Leaflet icon paths in Vite
delete L.Icon.Default.prototype._getIconUrl;
L.Icon.Default.mergeOptions({
  iconRetinaUrl: 'https://unpkg.com/leaflet@1.9.4/dist/images/marker-icon-2x.png',
  iconUrl: 'https://unpkg.com/leaflet@1.9.4/dist/images/marker-icon.png',
  shadowUrl: 'https://unpkg.com/leaflet@1.9.4/dist/images/marker-shadow.png',
});

// Custom Tactical Radar SVG Airport Marker Icon
const createTacticalAirportIcon = (icao, isSelected = false, status = 'SAFE') => {
  const color = isSelected ? '#00d4ff' : status === 'DANGEROUS' ? '#ff4444' : status === 'CAUTION' ? '#ffb800' : '#00ff88';
  const size = isSelected ? 38 : 30;

  const html = `
    <div style="position: relative; width: ${size}px; height: ${size}px; display: flex; align-items: center; justify-content: center;">
      ${isSelected ? `<div style="position: absolute; inset: -4px; border-radius: 50%; border: 1.5px solid ${color}; animation: ping 2s cubic-bezier(0, 0, 0.2, 1) infinite; opacity: 0.75;"></div>` : ''}
      <div style="background: #090e1a; border: 2px solid ${color}; border-radius: 50%; width: 100%; height: 100%; display: flex; flex-direction: column; align-items: center; justify-content: center; box-shadow: 0 0 12px ${color}80;">
        <span style="color: #ffffff; font-family: monospace; font-size: ${isSelected ? 9 : 8}px; font-weight: bold; line-height: 1;">${icao.slice(1)}</span>
      </div>
    </div>
  `;

  return L.divIcon({
    html,
    className: 'custom-tactical-marker',
    iconSize: [size, size],
    iconAnchor: [size / 2, size / 2],
  });
};

// Map View Recenter Controller Component
const MapController = ({ center, zoom }) => {
  const map = useMap();
  useEffect(() => {
    if (center && center[0] && center[1]) {
      map.flyTo(center, zoom, { duration: 1.2 });
    }
  }, [center, zoom, map]);
  return null;
};

/**
 * Tactical Aeronautical Map
 * Displays airports with coordinates, flight corridor paths, and radar range rings.
 */
export const TacticalAeroMap = ({
  airports = [],
  activeIcao = 'VIDP',
  waypoints = [],
  onSelectAirport = null,
  className = '',
}) => {
  const [selectedPin, setSelectedPin] = useState(null);

  // Find active airport coordinates or default to Delhi (VIDP)
  const activeAirport = airports.find((a) => a.icaoCode === activeIcao) || airports[0];
  const centerLat = activeAirport?.latitude || 28.5562;
  const centerLon = activeAirport?.longitude || 77.1000;

  // Filter airports that have valid lat/lon coordinates
  const validAirports = airports.filter(
    (a) => a.latitude != null && a.longitude != null && !isNaN(a.latitude) && !isNaN(a.longitude)
  );

  // Build route polyline coordinates if multiple waypoints exist
  const routeCoords = waypoints
    .map((code) => {
      const apt = airports.find((a) => a.icaoCode === code);
      return apt?.latitude && apt?.longitude ? [apt.latitude, apt.longitude] : null;
    })
    .filter(Boolean);

  return (
    <div className={`bg-[#0e1627] border border-slate-800 rounded-2xl p-5 shadow-2xl overflow-hidden relative ${className}`}>
      {/* Header */}
      <div className="flex flex-col sm:flex-row sm:items-center justify-between pb-4 mb-4 border-b border-slate-800/80 gap-3">
        <div className="flex items-center gap-2.5">
          <div className="p-2 rounded-xl bg-cyan-500/10 border border-cyan-500/30 text-cyan-400">
            <Compass className="w-5 h-5 animate-spin" style={{ animationDuration: '30s' }} />
          </div>
          <div>
            <h3 className="font-bold text-slate-100 text-sm tracking-wide uppercase font-sans">
              Tactical Aeronautical Flight Corridor Map
            </h3>
            <p className="text-[11px] text-slate-400 font-mono">
              Live geospatial radar • Indian FIRs & Global Hubs ({validAirports.length} mapped facilities)
            </p>
          </div>
        </div>

        <div className="flex items-center gap-2 font-mono text-xs">
          <span className="flex items-center gap-1 text-emerald-400">
            <span className="w-2 h-2 rounded-full bg-emerald-400" /> Safe
          </span>
          <span className="flex items-center gap-1 text-cyan-400">
            <span className="w-2 h-2 rounded-full bg-cyan-400" /> Active HUD
          </span>
        </div>
      </div>

      {/* Leaflet Map Canvas Box */}
      <div className="w-full h-[420px] rounded-xl overflow-hidden border border-slate-800 shadow-inner relative z-10">
        <MapContainer
          center={[centerLat, centerLon]}
          zoom={5}
          scrollWheelZoom={true}
          style={{ width: '100%', height: '100%', background: '#090e1a' }}
        >
          {/* Esri World Dark Gray basemap (free, no API key required) */}
          <TileLayer
            attribution='Tiles &copy; Esri &mdash; Esri, DeLorme, NAVTEQ'
            url="https://server.arcgisonline.com/ArcGIS/rest/services/Canvas/World_Dark_Gray_Base/MapServer/tile/{z}/{y}/{x}"
            maxZoom={16}
          />

          <MapController center={[centerLat, centerLon]} zoom={5} />

          {/* Tactical Range Rings around active airport (100 NM & 250 NM) */}
          {centerLat && centerLon && (
            <>
              {/* 100 Nautical Miles = 185,200 meters */}
              <Circle
                center={[centerLat, centerLon]}
                radius={185200}
                pathOptions={{
                  color: '#00d4ff',
                  weight: 1,
                  dashArray: '4, 6',
                  fillColor: '#00d4ff',
                  fillOpacity: 0.03,
                }}
              />
              {/* 250 Nautical Miles = 463,000 meters */}
              <Circle
                center={[centerLat, centerLon]}
                radius={463000}
                pathOptions={{
                  color: '#1e3a5f',
                  weight: 1,
                  dashArray: '2, 8',
                  fillColor: '#091124',
                  fillOpacity: 0.02,
                }}
              />
            </>
          )}

          {/* Flight Corridor Geodesic Route Lines */}
          {routeCoords.length > 1 && (
            <Polyline
              positions={routeCoords}
              pathOptions={{
                color: '#00d4ff',
                weight: 3,
                dashArray: '6, 6',
                opacity: 0.85,
              }}
            />
          )}

          {/* Mapped Airport Pins */}
          {validAirports.map((airport) => {
            const isSelected = airport.icaoCode === activeIcao;
            const icon = createTacticalAirportIcon(airport.icaoCode, isSelected, 'SAFE');

            return (
              <Marker
                key={airport.icaoCode}
                position={[airport.latitude, airport.longitude]}
                icon={icon}
                eventHandlers={{
                  click: () => {
                    cockpitAudio.playBeep(700, 0.03);
                    setSelectedPin(airport);
                  },
                }}
              >
                <Popup className="tactical-radar-popup">
                  <div className="bg-[#0b1220] text-slate-100 p-3 rounded-xl border border-slate-700 min-w-[200px] font-sans">
                    <div className="flex items-center justify-between pb-1.5 border-b border-slate-700">
                      <span className="font-mono font-bold text-cyan-400 text-sm">{airport.icaoCode}</span>
                      <span className="text-[10px] font-mono text-slate-400">{airport.elevationFt} FT MSL</span>
                    </div>
                    <div className="text-xs font-semibold text-slate-200 mt-1.5">{airport.name}</div>
                    <div className="text-[11px] text-slate-400 font-mono mt-1 space-y-0.5">
                      <div>Runway: <strong className="text-slate-200">{airport.runwayHeading}° MAG</strong> ({airport.runwayLengthFt} FT)</div>
                      <div>Coords: {airport.latitude.toFixed(3)}°, {airport.longitude.toFixed(3)}°</div>
                    </div>

                    {onSelectAirport && (
                      <button
                        onClick={() => {
                          cockpitAudio.playBeep(850, 0.04);
                          onSelectAirport(airport.icaoCode);
                        }}
                        className="mt-2.5 w-full py-1.5 bg-gradient-to-r from-cyan-500 to-blue-600 text-slate-950 text-xs font-bold rounded-lg flex items-center justify-center gap-1 cursor-pointer transition-all shadow-md"
                      >
                        <span>Load on Weather HUD</span>
                        <ArrowUpRight className="w-3.5 h-3.5" />
                      </button>
                    )}
                  </div>
                </Popup>
              </Marker>
            );
          })}
        </MapContainer>
      </div>

      {/* Map Footer Bar */}
      <div className="flex flex-wrap items-center justify-between gap-3 mt-3 text-xs font-mono text-slate-400 pt-2 border-t border-slate-800/60">
        <div className="flex items-center gap-2">
          <span>Active Station: <strong className="text-cyan-400 font-bold">{activeIcao}</strong></span>
          <span>•</span>
          <span>Center Coordinates: {centerLat.toFixed(4)}° N, {centerLon.toFixed(4)}° E</span>
        </div>
        <div className="text-slate-500 text-[11px]">
          Click any airport marker to inspect runway telemetry and load live METAR on HUD
        </div>
      </div>
    </div>
  );
};
