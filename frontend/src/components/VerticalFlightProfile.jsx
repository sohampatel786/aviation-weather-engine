import React, { useState } from 'react';
import { Mountain, Wind, Snowflake, Compass, ArrowUpRight, Gauge, AlertTriangle, ShieldCheck, CheckCircle2 } from 'lucide-react';

/**
 * Vertical Flight Profile & Terrain Slicer Cross-Section Component
 * Visualizes aircraft altitude flight path (Climb -> Cruise FL -> Descent),
 * ground terrain elevations, 0°C freezing level isotherm, and icing risk zones.
 */
export const VerticalFlightProfile = ({ performance = null, legEvaluations = [] }) => {
  const [hoveredPoint, setHoveredPoint] = useState(null);

  if (!performance || !performance.verticalProfile || performance.verticalProfile.length === 0) {
    return null;
  }

  const waypoints = performance.verticalProfile;
  const totalDistance = performance.totalDistanceNm || 100;
  const maxAltitude = Math.max(
    40000,
    (performance.cruiseAltitudeFt || 36000) + 5000
  );

  // SVG dimensions
  const svgWidth = 900;
  const svgHeight = 320;
  const paddingLeft = 65;
  const paddingRight = 45;
  const paddingTop = 35;
  const paddingBottom = 45;

  const plotWidth = svgWidth - paddingLeft - paddingRight;
  const plotHeight = svgHeight - paddingTop - paddingBottom;

  // Scale functions
  const scaleX = (distNm) => {
    return paddingLeft + (distNm / totalDistance) * plotWidth;
  };

  const scaleY = (altFt) => {
    return paddingTop + plotHeight - (altFt / maxAltitude) * plotHeight;
  };

  // Build Flight Path Polyline SVG Path
  const flightPathD = waypoints.reduce((acc, pt, idx) => {
    const x = scaleX(pt.cumulativeDistanceNm);
    const y = scaleY(pt.altitudeFt);
    return idx === 0 ? `M ${x} ${y}` : `${acc} L ${x} ${y}`;
  }, '');

  // Build Ground Terrain SVG Polygon Path
  const terrainPoints = waypoints.map((pt) => ({
    x: scaleX(pt.cumulativeDistanceNm),
    y: scaleY(pt.terrainElevationFt || 0),
  }));

  const terrainPathD = `
    M ${scaleX(0)} ${scaleY(0)}
    ${terrainPoints.map((p) => `L ${p.x} ${p.y}`).join(' ')}
    L ${scaleX(totalDistance)} ${scaleY(0)}
    Z
  `;

  // Build Freezing Level Path
  const freezingPoints = waypoints.map((pt) => ({
    x: scaleX(pt.cumulativeDistanceNm),
    y: scaleY(pt.freezingLevelFt || 10000),
  }));

  const freezingPathD = `
    M ${freezingPoints[0].x} ${freezingPoints[0].y}
    ${freezingPoints.map((p) => `L ${p.x} ${p.y}`).join(' ')}
  `;

  return (
    <div className="bg-[#0b1120] border border-slate-800 rounded-2xl p-5 shadow-2xl space-y-4">
      {/* Header */}
      <div className="flex flex-col sm:flex-row sm:items-center justify-between pb-3 border-b border-slate-800/80 gap-2">
        <div className="flex items-center gap-2.5">
          <div className="p-2 rounded-xl bg-cyan-500/10 border border-cyan-500/30 text-cyan-400">
            <Mountain className="w-5 h-5" />
          </div>
          <div>
            <h3 className="font-bold text-slate-100 text-sm tracking-wide uppercase font-sans">
              Vertical Route Altitude & Terrain Profile
            </h3>
            <p className="text-[11px] text-slate-400 font-mono">
              Flight corridor cross-section • FL{(performance.cruiseAltitudeFt / 100).toFixed(0)} Cruise Level • Terrain Clearance
            </p>
          </div>
        </div>

        {/* Legend */}
        <div className="flex flex-wrap items-center gap-3 text-[11px] font-mono">
          <span className="flex items-center gap-1.5 text-cyan-400">
            <span className="w-3 h-0.5 bg-cyan-400 rounded-full inline-block" /> Flight Trajectory
          </span>
          <span className="flex items-center gap-1.5 text-sky-300">
            <span className="w-3 h-0.5 border-t border-dashed border-sky-400 inline-block" /> Freezing Level (0°C)
          </span>
          <span className="flex items-center gap-1.5 text-emerald-500">
            <span className="w-2.5 h-2.5 bg-emerald-950/80 border border-emerald-600/50 rounded-xs inline-block" /> Terrain Elevation
          </span>
        </div>
      </div>

      {/* SVG Canvas Container */}
      <div className="relative w-full overflow-x-auto bg-[#070b14] rounded-xl border border-slate-800/90 p-2 shadow-inner">
        <svg
          viewBox={`0 0 ${svgWidth} ${svgHeight}`}
          className="w-full h-auto min-w-[700px] select-none"
        >
          <defs>
            {/* Terrain Gradient */}
            <linearGradient id="terrainGradient" x1="0%" y1="0%" x2="0%" y2="100%">
              <stop offset="0%" stopColor="#10b981" stopOpacity="0.45" />
              <stop offset="40%" stopColor="#064e3b" stopOpacity="0.30" />
              <stop offset="100%" stopColor="#022c22" stopOpacity="0.10" />
            </linearGradient>

            {/* Flight Path Glow */}
            <filter id="flightGlow" x="-20%" y="-20%" width="140%" height="140%">
              <feGaussianBlur stdDeviation="3" result="glow" />
              <feComposite in="SourceGraphic" in2="glow" operator="over" />
            </filter>

            {/* Trajectory Area Gradient */}
            <linearGradient id="trajectoryArea" x1="0%" y1="0%" x2="0%" y2="100%">
              <stop offset="0%" stopColor="#00d4ff" stopOpacity="0.18" />
              <stop offset="100%" stopColor="#00d4ff" stopOpacity="0.0" />
            </linearGradient>
          </defs>

          {/* Grid lines (Altitude FL100, FL200, FL300, FL400) */}
          {[10000, 20000, 30000, 40000].map((alt) => {
            const y = scaleY(alt);
            return (
              <g key={alt}>
                <line
                  x1={paddingLeft}
                  y1={y}
                  x2={svgWidth - paddingRight}
                  y2={y}
                  stroke="#1e293b"
                  strokeWidth="1"
                  strokeDasharray="4, 4"
                />
                <text
                  x={paddingLeft - 8}
                  y={y + 3.5}
                  fill="#64748b"
                  fontSize="9"
                  fontFamily="monospace"
                  textAnchor="end"
                >
                  FL{(alt / 100).toFixed(0)} ({alt.toLocaleString()}′)
                </text>
              </g>
            );
          })}

          {/* Distance ticks on X axis */}
          {[0, 0.25, 0.5, 0.75, 1.0].map((fraction) => {
            const dist = Math.round(totalDistance * fraction);
            const x = scaleX(dist);
            return (
              <g key={fraction}>
                <line
                  x1={x}
                  y1={svgHeight - paddingBottom}
                  x2={x}
                  y2={svgHeight - paddingBottom + 5}
                  stroke="#334155"
                  strokeWidth="1"
                />
                <text
                  x={x}
                  y={svgHeight - paddingBottom + 18}
                  fill="#64748b"
                  fontSize="9"
                  fontFamily="monospace"
                  textAnchor="middle"
                >
                  {dist} NM
                </text>
              </g>
            );
          })}

          {/* Ground Terrain Fill */}
          <path d={terrainPathD} fill="url(#terrainGradient)" />
          <path
            d={`M ${terrainPoints[0].x} ${terrainPoints[0].y} ${terrainPoints.map((p) => `L ${p.x} ${p.y}`).join(' ')}`}
            fill="none"
            stroke="#10b981"
            strokeWidth="1.5"
          />

          {/* Freezing Level Isotherm (0°C) Line */}
          <path
            d={freezingPathD}
            fill="none"
            stroke="#38bdf8"
            strokeWidth="1.5"
            strokeDasharray="4, 4"
            opacity="0.8"
          />

          {/* Flight Path Area Fill Under Curve */}
          <path
            d={`
              ${flightPathD}
              L ${scaleX(totalDistance)} ${scaleY(0)}
              L ${scaleX(0)} ${scaleY(0)}
              Z
            `}
            fill="url(#trajectoryArea)"
          />

          {/* Flight Path Line */}
          <path
            d={flightPathD}
            fill="none"
            stroke="#00d4ff"
            strokeWidth="2.5"
            filter="url(#flightGlow)"
          />

          {/* Waypoint Markers on Flight Path */}
          {waypoints.map((pt, idx) => {
            const x = scaleX(pt.cumulativeDistanceNm);
            const y = scaleY(pt.altitudeFt);
            const isHovered = hoveredPoint === idx;

            return (
              <g
                key={idx}
                onMouseEnter={() => setHoveredPoint(idx)}
                onMouseLeave={() => setHoveredPoint(null)}
                className="cursor-pointer"
              >
                {/* Vertical Guideline */}
                <line
                  x1={x}
                  y1={y}
                  x2={x}
                  y2={svgHeight - paddingBottom}
                  stroke={isHovered ? '#00d4ff' : '#1e293b'}
                  strokeWidth={isHovered ? '1.5' : '1'}
                  strokeDasharray={isHovered ? '2, 2' : '4, 4'}
                />

                {/* Waypoint Dot */}
                <circle
                  cx={x}
                  cy={y}
                  r={isHovered ? 6 : 4}
                  fill={pt.icingRisk ? '#f59e0b' : '#00d4ff'}
                  stroke="#090e1a"
                  strokeWidth="2"
                  className="transition-all"
                />

                {/* Label Text */}
                <text
                  x={x}
                  y={y - 10}
                  fill={isHovered ? '#ffffff' : pt.icingRisk ? '#f59e0b' : '#94a3b8'}
                  fontSize={isHovered ? '11' : '9.5'}
                  fontWeight={isHovered ? 'bold' : 'normal'}
                  fontFamily="monospace"
                  textAnchor="middle"
                >
                  {pt.label}
                </text>
              </g>
            );
          })}
        </svg>
      </div>

      {/* Hovered Waypoint Interactive HUD Inspection Box */}
      {hoveredPoint !== null && waypoints[hoveredPoint] && (
        <div className="p-3 bg-slate-950/90 border border-cyan-500/40 rounded-xl flex flex-wrap items-center justify-between gap-4 text-xs font-mono text-slate-300 animate-in fade-in duration-150 shadow-lg">
          <div className="flex items-center gap-2">
            <span className="w-2 h-2 rounded-full bg-cyan-400 animate-ping" />
            <span className="font-bold text-white text-sm">
              {waypoints[hoveredPoint].label}
            </span>
            <span className="text-slate-500">
              ({waypoints[hoveredPoint].flightPhase} PHASE)
            </span>
          </div>

          <div className="flex flex-wrap items-center gap-4 text-[11px]">
            <div>
              <span className="text-slate-500">DIST: </span>
              <strong className="text-cyan-300">{waypoints[hoveredPoint].cumulativeDistanceNm} NM</strong>
            </div>
            <div>
              <span className="text-slate-500">ALTITUDE: </span>
              <strong className="text-white">
                {waypoints[hoveredPoint].altitudeFt.toLocaleString()} FT (FL{(waypoints[hoveredPoint].altitudeFt / 100).toFixed(0)})
              </strong>
            </div>
            <div>
              <span className="text-slate-500">TERRAIN: </span>
              <strong className="text-emerald-400">{waypoints[hoveredPoint].terrainElevationFt.toLocaleString()} FT</strong>
            </div>
            <div>
              <span className="text-slate-500">FREEZING LVL: </span>
              <strong className="text-sky-300">{waypoints[hoveredPoint].freezingLevelFt.toLocaleString()} FT</strong>
            </div>
            <div>
              <span className="text-slate-500">OAT: </span>
              <strong className="text-slate-200">{waypoints[hoveredPoint].outsideAirTempC.toFixed(1)}°C</strong>
            </div>
            {waypoints[hoveredPoint].icingRisk && (
              <span className="px-2 py-0.5 rounded-md bg-amber-500/20 border border-amber-500/40 text-amber-300 font-bold flex items-center gap-1">
                <Snowflake className="w-3 h-3" /> ICING RISK
              </span>
            )}
          </div>
        </div>
      )}
    </div>
  );
};
