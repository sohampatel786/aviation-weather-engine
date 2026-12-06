import React, { useState, useEffect } from 'react';
import { Plane, AlertTriangle, ShieldCheck, ShieldAlert, Wind, Navigation, Gauge, Radio } from 'lucide-react';
import { cockpitAudio } from '../utils/cockpitAudio';

/**
 * 3D Perspective Cockpit Approach HUD
 *
 * Simulates the pilot's cockpit windshield view on final approach:
 * - 3D Perspective Runway geometry angled to magnetic heading
 * - Dynamic PAPI (Precision Approach Path Indicator) lights
 * - Aircraft Flight Director reticle illustrating Crab / Drift Angle into crosswind
 * - Real-time wind vector drift visualization
 */
export const CockpitApproachHUD = ({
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
  const isVrb = windDirection === 'VRB' || windDirection == null;
  const windDirNum = isVrb ? 0 : parseFloat(windDirection) || 0;
  const rwyHeadingNum = parseFloat(runwayHeading) || 0;

  // Calculate crab angle if not provided
  let effectiveCrab = crabAngleDeg;
  let crosswind = calculatedCrosswindKt;
  let headwind = headwindKt;

  if (!isVrb) {
    let d = Math.abs(windDirNum - rwyHeadingNum) % 360;
    if (d > 180) d = 360 - d;
    const rad = d * Math.PI / 180;
    if (crosswind === null) crosswind = Math.round(windSpeedKt * Math.sin(rad) * 10) / 10;
    if (headwind === null) headwind = Math.round(windSpeedKt * Math.cos(rad) * 10) / 10;
    if (effectiveCrab === null) {
      // Standard Vref ~ 120 kt
      const ratio = Math.min(1, Math.max(-1, (crosswind || 0) / 120));
      effectiveCrab = Math.round(Math.asin(ratio) * (180 / Math.PI) * 10) / 10;
    }
  }

  // Determine wind relative side (blowing from Left or Right of runway)
  const relativeAngle = ((windDirNum - rwyHeadingNum + 360) % 360);
  const isWindFromLeft = relativeAngle > 180 && relativeAngle < 360;
  const crabDirectionMultiplier = isWindFromLeft ? -1 : 1;
  const visualCrabDeg = (effectiveCrab || 0) * crabDirectionMultiplier;

  // Sound alert on status change
  useEffect(() => {
    if (crosswindStatus === 'DANGEROUS') {
      cockpitAudio.playWarningAlert();
    } else if (crosswindStatus === 'CAUTION') {
      cockpitAudio.playCautionAlert();
    }
  }, [crosswindStatus]);

  const STYLES = {
    SAFE: {
      hudColor: '#00ff88',
      text: 'text-emerald-400',
      badge: 'bg-emerald-500/20 text-emerald-400 border-emerald-500/40',
      banner: 'bg-emerald-950/70 border-emerald-500/50',
      icon: <ShieldCheck className="w-4 h-4 text-emerald-400" />,
      callout: 'CLEARED FOR APPROACH & LANDING',
    },
    CAUTION: {
      hudColor: '#ffb800',
      text: 'text-amber-400',
      badge: 'bg-amber-500/20 text-amber-400 border-amber-500/40',
      banner: 'bg-amber-950/70 border-amber-500/50',
      icon: <AlertTriangle className="w-4 h-4 text-amber-400" />,
      callout: 'CAUTION: HEIGHTENED CROSSWIND CORRECTION REQUIRED',
    },
    DANGEROUS: {
      hudColor: '#ff4444',
      text: 'text-rose-400',
      badge: 'bg-rose-500/20 text-rose-400 border-rose-500/40',
      banner: 'bg-rose-950/70 border-rose-500/50',
      icon: <ShieldAlert className="w-4 h-4 text-rose-400" />,
      callout: 'GO-AROUND MANDATED: CROSSWIND EXCEEDS LIMIT',
    },
    UNCERTAIN: {
      hudColor: '#94a3b8',
      text: 'text-slate-400',
      badge: 'bg-slate-700/30 text-slate-300 border-slate-600',
      banner: 'bg-slate-900/70 border-slate-700',
      icon: <Radio className="w-4 h-4 text-slate-400" />,
      callout: 'VARIABLE WIND ESTIMATION ACTIVE',
    },
  };

  const s = STYLES[crosswindStatus] || STYLES.UNCERTAIN;
  const rwyNum = String(Math.round(rwyHeadingNum / 10)).padStart(2, '0');

  return (
    <div className="bg-[#0c1424] border border-slate-800 rounded-2xl p-5 shadow-2xl overflow-hidden relative">
      {/* HUD Header */}
      <div className="flex flex-col sm:flex-row sm:items-center justify-between pb-3 mb-4 border-b border-slate-800/80 gap-2">
        <div className="flex items-center gap-2">
          <Plane className="w-5 h-5 text-cyan-400" />
          <div>
            <h3 className="font-semibold text-slate-100 text-sm tracking-wide uppercase">
              Cockpit Approach Windshield HUD (3D Vector View)
            </h3>
            <p className="text-[11px] text-slate-400 font-mono">
              Aligned on final approach for Runway {rwyNum} ({String(rwyHeadingNum).padStart(3, '0')}° MAG)
            </p>
          </div>
        </div>

        <span className={`px-2.5 py-1 rounded-full text-xs font-semibold border flex items-center gap-1.5 self-start sm:self-auto ${s.badge}`}>
          {s.icon} {crosswindStatus}
        </span>
      </div>

      {/* 3D Perspective HUD Display Box */}
      <div className="relative w-full h-[320px] bg-[#070b14] rounded-xl overflow-hidden border border-slate-800 shadow-inner flex items-center justify-center select-none">
        {/* Synthetic Horizon & Ground Grid */}
        <div className="absolute inset-0 bg-gradient-to-b from-[#091124] via-[#0b162c] to-[#050810]" />

        {/* Tactical Pitch Ladder & Flight Grid */}
        <svg className="absolute inset-0 w-full h-full pointer-events-none opacity-40">
          <line x1="15%" y1="45%" x2="85%" y2="45%" stroke="#00d4ff" strokeWidth="0.75" strokeDasharray="6 4" />
          <line x1="25%" y1="35%" x2="75%" y2="35%" stroke="#1e3a5f" strokeWidth="0.5" strokeDasharray="4 4" />
          <line x1="25%" y1="55%" x2="75%" y2="55%" stroke="#1e3a5f" strokeWidth="0.5" strokeDasharray="4 4" />
          {/* Horizon Line */}
          <line x1="0" y1="50%" x2="100%" y2="50%" stroke="#00d4ff" strokeWidth="1" opacity="0.6" />
        </svg>

        {/* 3D Perspective Runway Canvas / SVG */}
        <svg viewBox="0 0 600 320" className="w-full h-full relative z-10">
          {/* Runway Perspective Trapezoid (converges at horizon y=160) */}
          <polygon
            points="285,160 315,160 390,320 210,320"
            fill="#121e33"
            stroke="#1e3a5f"
            strokeWidth="1.5"
          />

          {/* Runway Centerline Dashes */}
          <line x1="300" y1="160" x2="300" y2="185" stroke="#f8fafc" strokeWidth="1.5" />
          <line x1="300" y1="195" x2="300" y2="230" stroke="#f8fafc" strokeWidth="2.5" />
          <line x1="300" y1="245" x2="300" y2="300" stroke="#f8fafc" strokeWidth="4" />

          {/* Runway Threshold Stripes (Piano Keys) */}
          {[-50, -35, -20, -5, 10, 25, 40, 55].map((off, i) => (
            <line
              key={i}
              x1={300 + off * 1.3}
              y1="305"
              x2={300 + off * 1.3}
              y2="318"
              stroke="#ffffff"
              strokeWidth="2.5"
            />
          ))}

          {/* Runway Identification Number */}
          <text
            x="300"
            y="290"
            textAnchor="middle"
            fill="#ffffff"
            fontSize="18"
            fontWeight="bold"
            fontFamily="JetBrains Mono, monospace"
            letterSpacing="2"
          >
            {rwyNum}
          </text>

          {/* Runway Edge Lights (Green at threshold, White along edges) */}
          <circle cx="210" cy="318" r="3.5" fill="#00ff88" className="animate-pulse" />
          <circle cx="390" cy="318" r="3.5" fill="#00ff88" className="animate-pulse" />
          <circle cx="240" cy="250" r="2.5" fill="#ffffff" opacity="0.9" />
          <circle cx="360" cy="250" r="2.5" fill="#ffffff" opacity="0.9" />
          <circle cx="270" cy="200" r="2" fill="#ffffff" opacity="0.7" />
          <circle cx="330" cy="200" r="2" fill="#ffffff" opacity="0.7" />

          {/* PAPI Glideslope Lights (Left of Runway) */}
          <g transform="translate(160, 260)">
            <rect x="-5" y="-5" width="45" height="14" rx="3" fill="#0b1220" stroke="#1e2d4a" />
            <circle cx="5" cy="2" r="3" fill="#ffffff" className="animate-pulse" />
            <circle cx="15" cy="2" r="3" fill="#ffffff" className="animate-pulse" />
            <circle cx="25" cy="2" r="3" fill="#ff4444" />
            <circle cx="35" cy="2" r="3" fill="#ff4444" />
            <text x="20" y="18" textAnchor="middle" fill="#64748b" fontSize="7" fontFamily="monospace">PAPI (ON SLOPE)</text>
          </g>

          {/* Dynamic Crosswind Vector Ribbon */}
          {!isVrb && windSpeedKt > 0 && (
            <g transform={`translate(${isWindFromLeft ? 80 : 520}, 80)`}>
              {/* Wind source circle */}
              <circle cx="0" cy="0" r="28" fill="#0b1220" stroke={s.hudColor} strokeWidth="1.5" />
              {/* Wind arrow pointing across */}
              <line
                x1={isWindFromLeft ? -15 : 15}
                y1="0"
                x2={isWindFromLeft ? 15 : -15}
                y2="0"
                stroke={s.hudColor}
                strokeWidth="3"
                markerEnd="url(#arrow)"
              />
              <polygon
                points={isWindFromLeft ? '15,-5 25,0 15,5' : '-15,-5 -25,0 -15,5'}
                fill={s.hudColor}
              />
              <text x="0" y="-8" textAnchor="middle" fill={s.hudColor} fontSize="9" fontWeight="bold" fontFamily="monospace">
                {windSpeedKt} KT
              </text>
              <text x="0" y="16" textAnchor="middle" fill="#94a3b8" fontSize="8" fontFamily="monospace">
                {isWindFromLeft ? '◀ FROM LEFT' : 'FROM RIGHT ▶'}
              </text>
            </g>
          )}

          {/* HUD Aircraft Reticle with Crab Angle Yaw */}
          <g transform={`translate(300, 160)`}>
            {/* Center Runway Aimpoint Reticle */}
            <circle cx="0" cy="0" r="16" fill="none" stroke="#00d4ff" strokeWidth="1" strokeDasharray="4 3" />
            <line x1="-24" y1="0" x2="-8" y2="0" stroke="#00d4ff" strokeWidth="1.5" />
            <line x1="8" y1="0" x2="24" y2="0" stroke="#00d4ff" strokeWidth="1.5" />
            <line x1="0" y1="-24" x2="0" y2="-8" stroke="#00d4ff" strokeWidth="1.5" />
            <line x1="0" y1="8" x2="0" y2="24" stroke="#00d4ff" strokeWidth="1.5" />

            {/* Aircraft Silhouette Rotated to Crab Angle */}
            <g transform={`rotate(${visualCrabDeg})`}>
              {/* Aircraft Nose & Wings */}
              <path
                d="M 0,-26 L 5,-10 L 26,-4 L 26,0 L 5,0 L 5,16 L 14,20 L 14,23 L 0,21 L -14,23 L -14,20 L -5,16 L -5,0 L -26,0 L -26,-4 L -5,-10 Z"
                fill={s.hudColor}
                stroke="#0b1220"
                strokeWidth="1"
                opacity="0.95"
              />
              {/* Flight Director Velocity Vector Vector Line */}
              <line x1="0" y1="-26" x2="0" y2="-45" stroke={s.hudColor} strokeWidth="2" strokeDasharray="3 2" />
              <circle cx="0" cy="-45" r="3" fill={s.hudColor} />
            </g>

            {/* Crab Angle Callout Banner */}
            {effectiveCrab != null && (
              <g transform={`translate(${visualCrabDeg > 0 ? 55 : -55}, -20)`}>
                <rect x="-42" y="-12" width="84" height="20" rx="4" fill="#090e1a" stroke={s.hudColor} strokeWidth="1" />
                <text x="0" y="2" textAnchor="middle" dominantBaseline="middle" fill={s.hudColor} fontSize="9" fontWeight="bold" fontFamily="monospace">
                  CRAB {Math.abs(effectiveCrab)}° {visualCrabDeg > 0 ? '▶' : '◀'}
                </text>
              </g>
            )}
          </g>

          {/* HUD Pitch & Airspeed Telemetry Overlays */}
          <text x="25" y="45" fill="#00d4ff" fontSize="12" fontWeight="bold" fontFamily="monospace">
            HDG {String(rwyHeadingNum).padStart(3, '0')}°
          </text>
          <text x="25" y="65" fill="#94a3b8" fontSize="10" fontFamily="monospace">
            VREF: 125 KT
          </text>

          <text x="575" y="45" textAnchor="end" fill="#00d4ff" fontSize="12" fontWeight="bold" fontFamily="monospace">
            X-WIND {crosswind !== null ? `${crosswind} KT` : '0 KT'}
          </text>
          <text x="575" y="65" textAnchor="end" fill={headwind && headwind < 0 ? '#ff4444' : '#00ff88'} fontSize="10" fontFamily="monospace">
            {headwind !== null ? (headwind >= 0 ? `HW +${Math.round(headwind)} KT` : `TW -${Math.abs(Math.round(headwind))} KT`) : ''}
          </text>
        </svg>

        {/* Bottom Tactical Warning Strip */}
        <div className={`absolute bottom-3 left-4 right-4 px-3 py-1.5 rounded-lg border text-center text-xs font-mono font-bold tracking-wider z-20 ${s.banner}`}>
          <span className={s.text}>{s.callout}</span>
        </div>
      </div>

      {/* Explanatory telemetry footer */}
      <div className="grid grid-cols-1 sm:grid-cols-3 gap-3 mt-4 text-xs font-mono">
        <div className="bg-slate-900/80 border border-slate-800 rounded-xl p-2.5">
          <div className="text-[10px] text-slate-400 uppercase mb-0.5">Aircraft Heading Adjustment</div>
          <div className="text-slate-200 font-bold">
            {effectiveCrab ? `${effectiveCrab}° ${isWindFromLeft ? 'Nose Left' : 'Nose Right'}` : '0° (Aligned)'}
          </div>
        </div>

        <div className="bg-slate-900/80 border border-slate-800 rounded-xl p-2.5">
          <div className="text-[10px] text-slate-400 uppercase mb-0.5">Aircraft Crosswind Margin</div>
          <div className={`font-bold ${s.text}`}>
            {crosswind !== null ? `${crosswind} / ${maxCrosswindLimitKt} KT max (${Math.round((crosswind / maxCrosswindLimitKt) * 100)}%)` : '—'}
          </div>
        </div>

        <div className="bg-slate-900/80 border border-slate-800 rounded-xl p-2.5">
          <div className="text-[10px] text-slate-400 uppercase mb-0.5">Aerodynamic Action</div>
          <div className="text-slate-300 font-bold">
            {crosswindStatus === 'DANGEROUS' ? 'Abnormal Yaw — Abort' : crosswindStatus === 'CAUTION' ? 'Wing-Low & Opposite Rudder' : 'Standard Decrab Flare'}
          </div>
        </div>
      </div>
    </div>
  );
};
