import React, { useState, useEffect, useRef } from 'react';
import { Compass, Wind, Navigation, Radio, CheckCircle, AlertTriangle, ShieldAlert, HelpCircle, Layers, Sliders, Eye } from 'lucide-react';
import { CockpitApproachHUD } from './CockpitApproachHUD';
import { cockpitAudio } from '../utils/cockpitAudio';

/**
 * Tactical Wind Vector Radar & 360° Aerodynamic Stream Engine
 *
 * Combines:
 * 1. 360° Military-grade Tactical Compass with canvas wind streamline particles
 * 2. Runway magnetic orientation with threshold markings and runway ID
 * 3. Aircraft Crab Angle & Drift visualizer
 * 4. Interactive Wind Lab (Interactive wind dial & speed sliders)
 * 5. 3D Cockpit Approach View toggle
 */
export const TacticalWindVectorRadar = ({
  runwayHeading = 90,
  runwayLengthFt = 10000,
  windDirection = '240',
  windSpeedKt = 15,
  gustSpeedKt = null,
  maxCrosswindLimitKt = 20,
  crosswindStatus = 'SAFE',
  calculatedCrosswindKt = null,
  crabAngleDeg = null,
  headwindKt = null,
  aircraftName = 'Aircraft',
}) => {
  const [activeView, setActiveView] = useState('compass'); // 'compass' | 'approach' | 'sandbox'
  const [simWindDir, setSimWindDir] = useState(windDirection === 'VRB' ? 240 : parseFloat(windDirection) || 240);
  const [simWindSpeed, setSimWindSpeed] = useState(windSpeedKt || 15);
  const canvasRef = useRef(null);

  // Sync simulated state when props change
  useEffect(() => {
    if (windDirection !== 'VRB' && windDirection != null) {
      setSimWindDir(parseFloat(windDirection) || 240);
    }
    setSimWindSpeed(windSpeedKt || 15);
  }, [windDirection, windSpeedKt]);

  // Use simulation values if in sandbox mode
  const currentWindDir = activeView === 'sandbox' ? simWindDir : (windDirection === 'VRB' ? 0 : parseFloat(windDirection) || 0);
  const currentWindSpeed = activeView === 'sandbox' ? simWindSpeed : (windSpeedKt || 0);
  const isVrb = activeView !== 'sandbox' && (windDirection === 'VRB' || windDirection == null);

  const rwyHeadingNum = parseFloat(runwayHeading) || 0;
  const oppositeHeading = (rwyHeadingNum + 180) % 360;
  const rwyPrimary = String(Math.round(rwyHeadingNum / 10)).padStart(2, '0');
  const rwyRecip = String(Math.round(oppositeHeading / 10) || 36).padStart(2, '0');

  // Calculate live vector math
  let angleDiff = 0;
  let crosswind = calculatedCrosswindKt;
  let headwind = headwindKt;
  let isTailwind = false;
  let liveCrab = crabAngleDeg;
  let computedStatus = crosswindStatus;

  if (!isVrb) {
    let d = Math.abs(currentWindDir - rwyHeadingNum) % 360;
    if (d > 180) d = 360 - d;
    angleDiff = d;
    const rad = d * Math.PI / 180;
    crosswind = Math.round(currentWindSpeed * Math.sin(rad) * 10) / 10;
    headwind = Math.round(currentWindSpeed * Math.cos(rad) * 10) / 10;
    if (headwind < 0) {
      isTailwind = true;
      headwind = Math.abs(headwind);
    }

    // Dynamic Crab Angle: arcsin(Crosswind / Vref (120kt))
    const ratio = Math.min(1, Math.max(-1, crosswind / 120));
    liveCrab = Math.round(Math.asin(ratio) * (180 / Math.PI) * 10) / 10;

    // Sandbox status determination
    if (activeView === 'sandbox') {
      if (crosswind > maxCrosswindLimitKt) computedStatus = 'DANGEROUS';
      else if (crosswind > maxCrosswindLimitKt * 0.6) computedStatus = 'CAUTION';
      else computedStatus = 'SAFE';
    }
  }

  const STYLES = {
    SAFE: {
      stroke: '#00ff88',
      glow: 'rgba(0,255,136,0.3)',
      text: 'text-emerald-400',
      bg: 'bg-emerald-950/60 border-emerald-500/40',
      badge: 'bg-emerald-500/20 text-emerald-400 border-emerald-500/40',
      icon: <CheckCircle className="w-3.5 h-3.5" />,
    },
    CAUTION: {
      stroke: '#ffb800',
      glow: 'rgba(255,184,0,0.3)',
      text: 'text-amber-400',
      bg: 'bg-amber-950/60 border-amber-500/40',
      badge: 'bg-amber-500/20 text-amber-400 border-amber-500/40',
      icon: <AlertTriangle className="w-3.5 h-3.5" />,
    },
    DANGEROUS: {
      stroke: '#ff4444',
      glow: 'rgba(255,68,68,0.3)',
      text: 'text-rose-400',
      bg: 'bg-rose-950/60 border-rose-500/40',
      badge: 'bg-rose-500/20 text-rose-400 border-rose-500/40',
      icon: <ShieldAlert className="w-3.5 h-3.5" />,
    },
    UNCERTAIN: {
      stroke: '#94a3b8',
      glow: 'rgba(148,163,184,0.3)',
      text: 'text-slate-400',
      bg: 'bg-slate-900/60 border-slate-700',
      badge: 'bg-slate-700/30 text-slate-300 border-slate-600',
      icon: <HelpCircle className="w-3.5 h-3.5" />,
    },
  };

  const s = STYLES[computedStatus] || STYLES.UNCERTAIN;

  // Compass geometry constants
  const C = 160;
  const R = 120;

  // Render wind streamlines on canvas overlay
  useEffect(() => {
    if (activeView === 'approach') return;
    const canvas = canvasRef.current;
    if (!canvas) return;
    const ctx = canvas.getContext('2d');
    let animId;

    const size = 320;
    canvas.width = size * window.devicePixelRatio;
    canvas.height = size * window.devicePixelRatio;
    ctx.scale(window.devicePixelRatio, window.devicePixelRatio);

    // Particle flow stream lines
    const flowAngleRad = ((currentWindDir + 180) % 360) * (Math.PI / 180);
    const speed = Math.max(0.6, Math.min(4, currentWindSpeed * 0.1));
    const vx = Math.cos(flowAngleRad) * speed;
    const vy = Math.sin(flowAngleRad) * speed;

    const particles = Array.from({ length: 45 }, () => ({
      x: Math.random() * size,
      y: Math.random() * size,
      len: 8 + Math.random() * 16,
      opacity: 0.15 + Math.random() * 0.35,
      speed: 0.7 + Math.random() * 0.6,
    }));

    const renderStreams = () => {
      ctx.clearRect(0, 0, size, size);

      // Only draw inside compass radius circle
      ctx.save();
      ctx.beginPath();
      ctx.arc(C, C, R - 5, 0, Math.PI * 2);
      ctx.clip();

      for (const p of particles) {
        p.x += vx * p.speed;
        p.y += vy * p.speed;

        if (p.x > size + 20) p.x = -10;
        if (p.x < -20) p.x = size + 10;
        if (p.y > size + 20) p.y = -10;
        if (p.y < -20) p.y = size + 10;

        const tailX = p.x - (vx * p.speed * 3);
        const tailY = p.y - (vy * p.speed * 3);

        ctx.strokeStyle = `rgba(0, 212, 255, ${p.opacity})`;
        ctx.lineWidth = 1;
        ctx.beginPath();
        ctx.moveTo(tailX, tailY);
        ctx.lineTo(p.x, p.y);
        ctx.stroke();
      }

      ctx.restore();
      animId = requestAnimationFrame(renderStreams);
    };

    renderStreams();

    return () => cancelAnimationFrame(animId);
  }, [currentWindDir, currentWindSpeed, activeView]);

  // Compass tick marks
  const ticks = [];
  for (let d = 0; d < 360; d += 10) {
    const major = d % 30 === 0;
    const cardinal = d % 90 === 0;
    const len = cardinal ? 14 : major ? 10 : 5;
    const rad = (d - 90) * Math.PI / 180;
    ticks.push({
      x1: C + (R - len) * Math.cos(rad),
      y1: C + (R - len) * Math.sin(rad),
      x2: C + R * Math.cos(rad),
      y2: C + R * Math.sin(rad),
      cardinal,
      major,
      label: cardinal ? (d === 0 ? 'N' : d === 90 ? 'E' : d === 180 ? 'S' : 'W') : major ? String(d / 10).padStart(2, '0') : null,
      labelX: C + (R - 24) * Math.cos(rad),
      labelY: C + (R - 24) * Math.sin(rad),
    });
  }

  // Wind vector arrow coordinates
  const windRad = (currentWindDir - 90) * Math.PI / 180;
  const wSX = C + (R - 12) * Math.cos(windRad);
  const wSY = C + (R - 12) * Math.sin(windRad);
  const wTX = C + 28 * Math.cos(windRad + Math.PI);
  const wTY = C + 28 * Math.sin(windRad + Math.PI);

  if (activeView === 'approach') {
    return (
      <div className="space-y-4">
        {/* View Switcher Header */}
        <div className="flex items-center justify-between">
          <div className="flex items-center gap-2">
            <button
              onClick={() => setActiveView('compass')}
              className="px-3 py-1.5 rounded-lg bg-slate-900 border border-slate-800 text-slate-300 hover:text-white text-xs font-semibold flex items-center gap-1.5 cursor-pointer"
            >
              <Compass className="w-3.5 h-3.5 text-cyan-400" /> Switch to Compass Radar
            </button>
            <button
              onClick={() => setActiveView('sandbox')}
              className="px-3 py-1.5 rounded-lg bg-slate-900 border border-slate-800 text-slate-300 hover:text-white text-xs font-semibold flex items-center gap-1.5 cursor-pointer"
            >
              <Sliders className="w-3.5 h-3.5 text-amber-400" /> Open Wind Simulator
            </button>
          </div>
          <span className="text-xs font-mono text-cyan-400 font-bold">3D COCKPIT HUD MODE</span>
        </div>

        <CockpitApproachHUD
          runwayHeading={runwayHeading}
          runwayLengthFt={runwayLengthFt}
          windDirection={windDirection}
          windSpeedKt={windSpeedKt}
          gustSpeedKt={gustSpeedKt}
          maxCrosswindLimitKt={maxCrosswindLimitKt}
          crosswindStatus={crosswindStatus}
          calculatedCrosswindKt={calculatedCrosswindKt}
          crabAngleDeg={crabAngleDeg}
          headwindKt={headwindKt}
          aircraftName={aircraftName}
        />
      </div>
    );
  }

  return (
    <div className="bg-[#0e1627] border border-slate-800 rounded-2xl p-5 shadow-2xl relative overflow-hidden">
      {/* Top Header & Tab Switcher */}
      <div className="flex flex-col sm:flex-row sm:items-center justify-between pb-3 mb-4 border-b border-slate-800/80 gap-3">
        <div className="flex items-center gap-2">
          <Compass className="w-5 h-5 text-cyan-400" />
          <div>
            <h3 className="font-semibold text-slate-100 text-sm tracking-wide uppercase">
              Tactical Wind Vector Radar & Runway Alignment
            </h3>
            <p className="text-[11px] text-slate-400 font-mono">
              Magnetic heading & aerodynamic airflow breakdown
            </p>
          </div>
        </div>

        <div className="flex items-center gap-2">
          <div className="flex bg-slate-950 p-1 rounded-xl border border-slate-800">
            <button
              onClick={() => { setActiveView('compass'); cockpitAudio.playBeep(650, 0.04); }}
              className={`px-3 py-1 rounded-lg text-xs font-semibold transition-all cursor-pointer ${
                activeView === 'compass' ? 'bg-cyan-500 text-slate-950 font-bold shadow-md shadow-cyan-500/20' : 'text-slate-400 hover:text-slate-200'
              }`}
            >
              Radar View
            </button>
            <button
              onClick={() => { setActiveView('approach'); cockpitAudio.playBeep(750, 0.04); }}
              className={`px-3 py-1 rounded-lg text-xs font-semibold transition-all cursor-pointer ${
                activeView === 'approach' ? 'bg-cyan-500 text-slate-950 font-bold' : 'text-slate-400 hover:text-slate-200'
              }`}
            >
              3D Cockpit View
            </button>
            <button
              onClick={() => { setActiveView('sandbox'); cockpitAudio.playBeep(850, 0.04); }}
              className={`px-3 py-1 rounded-lg text-xs font-semibold transition-all cursor-pointer ${
                activeView === 'sandbox' ? 'bg-amber-500 text-slate-950 font-bold' : 'text-slate-400 hover:text-slate-200'
              }`}
            >
              Wind Lab
            </button>
          </div>

          <span className={`px-2.5 py-1 rounded-full text-xs font-semibold border flex items-center gap-1.5 ${s.badge}`}>
            {s.icon} {computedStatus}
          </span>
        </div>
      </div>

      {/* Main Grid: Compass Visualizer on Left, Telemetry on Right */}
      <div className="grid grid-cols-1 md:grid-cols-12 gap-6 items-center">
        {/* Radar Compass Container */}
        <div className="md:col-span-7 flex justify-center relative">
          <div className="relative w-[280px] h-[280px] sm:w-[320px] sm:h-[320px]">
            {/* Background Canvas for Wind Streamlines */}
            <canvas
              ref={canvasRef}
              className="absolute inset-0 w-full h-full pointer-events-none z-10"
            />

            {/* SVG Compass Overlay */}
            <svg viewBox="0 0 320 320" className="w-full h-full select-none filter drop-shadow-xl relative z-20">
              {/* Outer Housing */}
              <circle cx={C} cy={C} r={R + 16} fill="#090e1a" stroke="#1e2d4a" strokeWidth="2" />
              <circle cx={C} cy={C} r={R} fill="#0b1322" stroke="#2a3f5f" strokeWidth="1.5" />
              <circle cx={C} cy={C} r={R * 0.66} fill="none" stroke="#1e2d4a" strokeWidth="1" strokeDasharray="3 3" opacity="0.6" />
              <circle cx={C} cy={C} r={R * 0.33} fill="none" stroke="#1e2d4a" strokeWidth="1" strokeDasharray="3 3" opacity="0.6" />

              {/* Compass Ticks & Headings */}
              {ticks.map((t) => (
                <g key={t.x1}>
                  <line
                    x1={t.x1}
                    y1={t.y1}
                    x2={t.x2}
                    y2={t.y2}
                    stroke={t.cardinal ? '#00d4ff' : t.major ? '#94a3b8' : '#334155'}
                    strokeWidth={t.cardinal ? 2 : t.major ? 1.5 : 1}
                  />
                  {t.label && (
                    <text
                      x={t.labelX}
                      y={t.labelY + 3.5}
                      textAnchor="middle"
                      dominantBaseline="middle"
                      className="text-[10px] font-mono font-bold"
                      fill={t.cardinal ? '#00d4ff' : '#94a3b8'}
                    >
                      {t.label}
                    </text>
                  )}
                </g>
              ))}

              {/* Physical Runway Orientation */}
              <g transform={`rotate(${rwyHeadingNum}, ${C}, ${C})`}>
                {/* Runway Surface */}
                <rect
                  x={C - 15}
                  y={C - 95}
                  width="30"
                  height="190"
                  rx="3"
                  fill="#152238"
                  stroke="#475569"
                  strokeWidth="1.5"
                />
                {/* Centerline */}
                <line x1={C} y1={C - 80} x2={C} y2={C + 80} stroke="#f8fafc" strokeWidth="2" strokeDasharray="8 6" />
                {/* Threshold lines */}
                <line x1={C - 11} y1={C - 88} x2={C + 11} y2={C - 88} stroke="#ffffff" strokeWidth="2" />
                <line x1={C - 11} y1={C + 88} x2={C + 11} y2={C + 88} stroke="#ffffff" strokeWidth="2" />
                {/* Reciprocal & Primary Runway Numbers */}
                <text x={C} y={C - 70} textAnchor="middle" transform={`rotate(180, ${C}, ${C - 70})`} fill="#ffffff" fontSize="10" fontWeight="bold" fontFamily="monospace">
                  {rwyRecip}
                </text>
                <text x={C} y={C + 77} textAnchor="middle" fill="#ffffff" fontSize="10" fontWeight="bold" fontFamily="monospace">
                  {rwyPrimary}
                </text>
              </g>

              {/* Wind Vector Vector Arrow (Where wind is blowing FROM) */}
              {isVrb ? (
                <g>
                  <circle cx={C} cy={C} r={R * 0.45} fill="none" stroke="#94a3b8" strokeWidth="2" strokeDasharray="6 4" className="animate-spin" style={{ animationDuration: '12s' }} />
                  <text x={C} y={C + 4} textAnchor="middle" fill="#94a3b8" fontSize="11" fontWeight="bold" fontFamily="monospace">
                    VRB {currentWindSpeed}KT
                  </text>
                </g>
              ) : (
                <g>
                  {/* Glowing Arrow Line */}
                  <line
                    x1={wSX}
                    y1={wSY}
                    x2={wTX}
                    y2={wTY}
                    stroke={s.stroke}
                    strokeWidth="3.5"
                    strokeLinecap="round"
                    filter="drop-shadow(0 0 6px rgba(0, 212, 255, 0.4))"
                  />
                  <circle cx={wSX} cy={wSY} r="4.5" fill={s.stroke} />
                  {/* Arrowhead */}
                  <polygon
                    points={`${wTX},${wTY} ${wTX + 12 * Math.cos(windRad - Math.PI / 6)},${wTY + 12 * Math.sin(windRad - Math.PI / 6)} ${wTX + 12 * Math.cos(windRad + Math.PI / 6)},${wTY + 12 * Math.sin(windRad + Math.PI / 6)}`}
                    fill={s.stroke}
                  />
                  {/* Wind Direction Tag */}
                  <g transform={`translate(${wSX}, ${wSY})`}>
                    <rect x="-26" y="-13" width="52" height="18" rx="4" fill="#090e1a" stroke={s.stroke} strokeWidth="1" />
                    <text x="0" y="0" textAnchor="middle" dominantBaseline="middle" fill={s.stroke} fontSize="9" fontWeight="bold" fontFamily="monospace">
                      {String(Math.round(currentWindDir)).padStart(3, '0')}°
                    </text>
                  </g>
                </g>
              )}

              {/* Aircraft Reticle Center Pivot */}
              <circle cx={C} cy={C} r="6" fill="#00d4ff" stroke="#090e1a" strokeWidth="2" />
            </svg>
          </div>
        </div>

        {/* Telemetry & Sandbox Controls */}
        <div className="md:col-span-5 flex flex-col gap-3">
          {/* If Sandbox active, show live sliders */}
          {activeView === 'sandbox' ? (
            <div className="bg-amber-950/20 border border-amber-500/40 rounded-xl p-4 space-y-3">
              <div className="text-xs font-bold text-amber-400 flex items-center gap-1.5 uppercase tracking-wider">
                <Sliders className="w-3.5 h-3.5" /> Interactive Wind Lab
              </div>

              {/* Wind Heading Slider */}
              <div className="space-y-1">
                <div className="flex justify-between text-xs font-mono">
                  <span className="text-slate-300">Wind Heading:</span>
                  <span className="text-amber-400 font-bold">{Math.round(simWindDir)}°</span>
                </div>
                <input
                  type="range"
                  min="0"
                  max="359"
                  value={simWindDir}
                  onChange={(e) => setSimWindDir(Number(e.target.value))}
                  className="w-full accent-amber-400 cursor-pointer"
                />
              </div>

              {/* Wind Speed Slider */}
              <div className="space-y-1">
                <div className="flex justify-between text-xs font-mono">
                  <span className="text-slate-300">Wind Velocity:</span>
                  <span className="text-amber-400 font-bold">{simWindSpeed} KT</span>
                </div>
                <input
                  type="range"
                  min="0"
                  max="55"
                  value={simWindSpeed}
                  onChange={(e) => setSimWindSpeed(Number(e.target.value))}
                  className="w-full accent-amber-400 cursor-pointer"
                />
              </div>

              <div className="text-[10px] text-slate-400 pt-1 border-t border-amber-500/20">
                Adjust sliders to test how crosswind angles and speed impact aircraft safety limits in real time.
              </div>
            </div>
          ) : (
            <>
              {/* Runway Data Box */}
              <div className="bg-slate-900/80 border border-slate-800 rounded-xl p-3">
                <div className="text-[10px] text-slate-400 uppercase tracking-wider mb-1">Assigned Runway</div>
                <div className="flex items-baseline justify-between">
                  <div className="text-base font-bold text-slate-100 font-mono">RWY {rwyPrimary} / {rwyRecip}</div>
                  <div className="text-xs font-semibold text-cyan-400 font-mono">{String(rwyHeadingNum).padStart(3, '0')}° MAG</div>
                </div>
              </div>

              {/* Wind Data Box */}
              <div className="bg-slate-900/80 border border-slate-800 rounded-xl p-3">
                <div className="text-[10px] text-slate-400 uppercase tracking-wider mb-1 flex items-center gap-1.5">
                  <Wind className="w-3.5 h-3.5 text-cyan-400" /> Active Wind Vector
                </div>
                <div className="flex items-baseline justify-between">
                  <div className="text-base font-bold text-slate-100 font-mono">
                    {isVrb ? 'VRB' : String(Math.round(currentWindDir)).padStart(3, '0') + '°'} @ {currentWindSpeed} KT
                  </div>
                  {gustSpeedKt && (
                    <span className="text-[10px] font-bold text-amber-400 bg-amber-950/60 px-2 py-0.5 rounded border border-amber-500/40">
                      GUST {gustSpeedKt} KT
                    </span>
                  )}
                </div>
              </div>
            </>
          )}

          {/* Aerodynamic Vector Breakdown */}
          <div className="bg-slate-900/80 border border-slate-800 rounded-xl p-3 space-y-1.5 text-xs font-mono">
            <div className="text-[10px] text-slate-400 uppercase tracking-wider font-sans">Vector Component Analysis</div>
            <div className="flex justify-between py-1 border-b border-slate-800/60">
              <span className="text-slate-400">Relative Wind Angle:</span>
              <span className="text-slate-200 font-bold">{isVrb ? 'Variable' : Math.round(angleDiff) + '°'}</span>
            </div>
            <div className="flex justify-between py-1 border-b border-slate-800/60">
              <span className="text-slate-400">Crosswind Component:</span>
              <span className={`font-bold ${s.text}`}>{crosswind !== null ? crosswind + ' KT' : 'N/A'}</span>
            </div>
            <div className="flex justify-between py-1 border-b border-slate-800/60">
              <span className="text-slate-400">{isTailwind ? 'Tailwind Component:' : 'Headwind Component:'}</span>
              <span className="text-slate-200 font-bold">{isVrb ? 'Uncertain' : Math.abs(headwind) + ' KT'}</span>
            </div>
            <div className="flex justify-between py-1">
              <span className="text-slate-400 flex items-center gap-1">
                <Navigation className="w-3 h-3 text-cyan-400" /> Approach Crab Angle:
              </span>
              <span className="font-bold text-cyan-400">{liveCrab !== null ? liveCrab + '°' : 'N/A'}</span>
            </div>
          </div>

          {/* Aircraft Limit Status Gauge */}
          <div className={`rounded-xl p-3 border ${s.bg}`}>
            <div className="flex items-center justify-between text-xs font-semibold">
              <span className="text-slate-300">Aircraft Limit: {maxCrosswindLimitKt} KT</span>
              <span className={s.text}>
                {crosswind !== null ? `${Math.round((crosswind / maxCrosswindLimitKt) * 100)}% of Limit` : 'N/A'}
              </span>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
};
