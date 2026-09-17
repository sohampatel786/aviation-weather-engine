import React from 'react';
import { Wind, Compass, AlertTriangle, CheckCircle, ShieldAlert, HelpCircle, Navigation } from 'lucide-react';

export const RunwayCompass = ({
  runwayHeading = 90,
  windDirection = '240',
  windSpeedKt = 15,
  gustSpeedKt = null,
  maxCrosswindLimitKt = 20,
  crosswindStatus = 'SAFE',
  calculatedCrosswindKt = null,
  crabAngleDeg = null,
  headwindKt = null,
}) => {
  const isVrb = windDirection === 'VRB' || windDirection == null;
  const windDirNum = isVrb ? 0 : parseFloat(windDirection) || 0;
  const rwyHeadingNum = parseFloat(runwayHeading) || 0;

  const oppositeHeading = (rwyHeadingNum + 180) % 360;
  const rwyPrimary = String(Math.round(rwyHeadingNum / 10)).padStart(2, '0');
  const rwyRecip = String(Math.round(oppositeHeading / 10) || 36).padStart(2, '0');

  let angleDiff = 0, crosswind = calculatedCrosswindKt, headwind = headwindKt, isTailwind = false;
  if (!isVrb) {
    let d = Math.abs(windDirNum - rwyHeadingNum) % 360;
    if (d > 180) d = 360 - d;
    angleDiff = d;
    const rad = d * Math.PI / 180;
    if (crosswind === null) crosswind = Math.round(windSpeedKt * Math.sin(rad) * 10) / 10;
    if (headwind === null) headwind = Math.round(windSpeedKt * Math.cos(rad) * 10) / 10;
    if (headwind < 0) { isTailwind = true; headwind = Math.abs(headwind); }
  }

  const STYLES = {
    SAFE: { stroke: '#00ff88', fill: 'rgba(0,255,136,0.15)', text: 'text-emerald-400', bg: 'bg-emerald-950/60 border-emerald-500/40', badge: 'bg-emerald-500/20 text-emerald-400 border-emerald-500/40', icon: <CheckCircle className="w-3.5 h-3.5" /> },
    CAUTION: { stroke: '#ffb800', fill: 'rgba(255,184,0,0.15)', text: 'text-amber-400', bg: 'bg-amber-950/60 border-amber-500/40', badge: 'bg-amber-500/20 text-amber-400 border-amber-500/40', icon: <AlertTriangle className="w-3.5 h-3.5" /> },
    DANGEROUS: { stroke: '#ff4444', fill: 'rgba(255,68,68,0.15)', text: 'text-rose-400', bg: 'bg-rose-950/60 border-rose-500/40', badge: 'bg-rose-500/20 text-rose-400 border-rose-500/40', icon: <ShieldAlert className="w-3.5 h-3.5" /> },
    UNCERTAIN: { stroke: '#94a3b8', fill: 'rgba(148,163,184,0.15)', text: 'text-slate-400', bg: 'bg-slate-900/60 border-slate-700', badge: 'bg-slate-700/30 text-slate-300 border-slate-600', icon: <HelpCircle className="w-3.5 h-3.5" /> },
  };
  const s = STYLES[crosswindStatus] || STYLES.UNCERTAIN;

  const C = 160, R = 120;
  const ticks = [];
  for (let d = 0; d < 360; d += 10) {
    const major = d % 30 === 0, cardinal = d % 90 === 0;
    const len = cardinal ? 14 : major ? 10 : 5;
    const rad = (d - 90) * Math.PI / 180;
    ticks.push({ x1: C + (R - len) * Math.cos(rad), y1: C + (R - len) * Math.sin(rad), x2: C + R * Math.cos(rad), y2: C + R * Math.sin(rad), major, cardinal,
      label: cardinal ? (d === 0 ? 'N' : d === 90 ? 'E' : d === 180 ? 'S' : 'W') : major ? String(d / 10).padStart(2, '0') : null,
      labelX: C + (R - 24) * Math.cos(rad), labelY: C + (R - 24) * Math.sin(rad) });
  }

  const windRad = (windDirNum - 90) * Math.PI / 180;
  const wSX = C + (R - 12) * Math.cos(windRad), wSY = C + (R - 12) * Math.sin(windRad);
  const wTX = C + 25 * Math.cos(windRad + Math.PI), wTY = C + 25 * Math.sin(windRad + Math.PI);

  return (
    <div className="bg-[#111a2e] border border-slate-800 rounded-2xl p-5 shadow-xl">
      <div className="flex items-center justify-between pb-3 mb-4 border-b border-slate-800/80">
        <div className="flex items-center gap-2"><Compass className="w-5 h-5 text-cyan-400" />
          <h3 className="font-semibold text-slate-100 text-sm tracking-wide uppercase">Runway Vector & Crosswind Compass</h3>
        </div>
        <span className={`px-2.5 py-1 rounded-full text-xs font-semibold border flex items-center gap-1.5 ${s.badge}`}>
          {s.icon} {crosswindStatus}
        </span>
      </div>

      <div className="grid grid-cols-1 md:grid-cols-12 gap-6 items-center">
        {/* SVG Compass */}
        <div className="md:col-span-7 flex justify-center">
          <div className="relative w-[280px] h-[280px] sm:w-[320px] sm:h-[320px]">
            <svg viewBox="0 0 320 320" className="w-full h-full select-none filter drop-shadow-md">
              <circle cx={C} cy={C} r={R + 15} fill="#0b1220" stroke="#1e2d4a" strokeWidth="2" />
              <circle cx={C} cy={C} r={R} fill="#0e172a" stroke="#2a3f5f" strokeWidth="1.5" />
              <circle cx={C} cy={C} r={R * 0.66} fill="none" stroke="#1e2d4a" strokeWidth="1" strokeDasharray="3 3" />
              <circle cx={C} cy={C} r={R * 0.33} fill="none" stroke="#1e2d4a" strokeWidth="1" strokeDasharray="3 3" />

              {ticks.map((t) => (
                <g key={t.x1}>
                  <line x1={t.x1} y1={t.y1} x2={t.x2} y2={t.y2}
                    stroke={t.cardinal ? '#00d4ff' : t.major ? '#94a3b8' : '#475569'}
                    strokeWidth={t.cardinal ? 2 : t.major ? 1.5 : 1} />
                  {t.label && <text x={t.labelX} y={t.labelY + 4} textAnchor="middle" dominantBaseline="middle"
                    className="text-[10px] font-mono font-semibold" fill={t.cardinal ? '#00d4ff' : '#94a3b8'}>
                    {t.label}</text>}
                </g>
              ))}

              {/* Runway rotated to heading */}
              <g transform={`rotate(${rwyHeadingNum}, ${C}, ${C})`}>
                <rect x={C - 14} y={C - 95} width="28" height="190" rx="3" fill="#1c2b45" stroke="#475569" strokeWidth="1.5" />
                <line x1={C} y1={C - 80} x2={C} y2={C + 80} stroke="#f8fafc" strokeWidth="2" strokeDasharray="8 6" />
                <line x1={C - 10} y1={C - 88} x2={C + 10} y2={C - 88} stroke="#fff" strokeWidth="2" />
                <line x1={C - 10} y1={C + 88} x2={C + 10} y2={C + 88} stroke="#fff" strokeWidth="2" />
                <text x={C} y={C - 70} textAnchor="middle" transform={`rotate(180, ${C}, ${C - 70})`} fill="#fff" fontSize="9" fontWeight="bold" fontFamily="monospace">{rwyRecip}</text>
                <text x={C} y={C + 76} textAnchor="middle" fill="#fff" fontSize="9" fontWeight="bold" fontFamily="monospace">{rwyPrimary}</text>
              </g>

              {/* Wind vector */}
              {isVrb ? (
                <g>
                  <circle cx={C} cy={C} r={R * 0.45} fill="none" stroke="#94a3b8" strokeWidth="2" strokeDasharray="6 4" className="animate-spin" style={{ animationDuration: '10s' }} />
                  <text x={C} y={C + 4} textAnchor="middle" fill="#94a3b8" fontSize="11" fontWeight="bold">VRB {windSpeedKt}KT</text>
                </g>
              ) : (
                <g>
                  <line x1={wSX} y1={wSY} x2={wTX} y2={wTY} stroke={s.stroke} strokeWidth="3.5" strokeLinecap="round" />
                  <circle cx={wSX} cy={wSY} r="4" fill={s.stroke} />
                  <polygon points={`${wTX},${wTY} ${wTX + 10 * Math.cos(windRad - Math.PI / 6)},${wTY + 10 * Math.sin(windRad - Math.PI / 6)} ${wTX + 10 * Math.cos(windRad + Math.PI / 6)},${wTY + 10 * Math.sin(windRad + Math.PI / 6)}`} fill={s.stroke} />
                  <g transform={`translate(${wSX}, ${wSY})`}>
                    <rect x="-24" y="-12" width="48" height="16" rx="4" fill="#0f172a" stroke={s.stroke} strokeWidth="1" />
                    <text x="0" y="-1" textAnchor="middle" dominantBaseline="middle" fill={s.stroke} fontSize="9" fontWeight="bold" fontFamily="monospace">{windDirection}°</text>
                  </g>
                </g>
              )}

              <circle cx={C} cy={C} r="5" fill="#00d4ff" stroke="#0b1220" strokeWidth="2" />
            </svg>
          </div>
        </div>

        {/* Data Panel */}
        <div className="md:col-span-5 flex flex-col gap-3">
          <div className="bg-slate-900/80 border border-slate-800 rounded-xl p-3">
            <div className="text-[10px] text-slate-400 uppercase tracking-wider mb-1">Runway</div>
            <div className="flex items-baseline justify-between">
              <div className="text-base font-bold text-slate-100 font-mono">RWY {rwyPrimary} / {rwyRecip}</div>
              <div className="text-xs font-semibold text-cyan-400 font-mono">{String(rwyHeadingNum).padStart(3, '0')}° MAG</div>
            </div>
          </div>

          <div className="bg-slate-900/80 border border-slate-800 rounded-xl p-3">
            <div className="text-[10px] text-slate-400 uppercase tracking-wider mb-1 flex items-center gap-1.5"><Wind className="w-3 h-3 text-cyan-400" /> Surface Wind</div>
            <div className="flex items-baseline justify-between">
              <div className="text-base font-bold text-slate-100 font-mono">{isVrb ? 'VRB' : String(windDirNum).padStart(3, '0') + '°'} @ {windSpeedKt} KT</div>
              {gustSpeedKt && <span className="text-[10px] font-bold text-amber-400 bg-amber-950/60 px-1.5 py-0.5 rounded border border-amber-500/40">GUST {gustSpeedKt} KT</span>}
            </div>
          </div>

          <div className="bg-slate-900/80 border border-slate-800 rounded-xl p-3 space-y-1.5 text-xs">
            <div className="text-[10px] text-slate-400 uppercase tracking-wider">Vector Decomposition</div>
            <div className="flex justify-between py-0.5 border-b border-slate-800/60"><span className="text-slate-400">Relative Angle:</span><span className="font-mono font-semibold text-slate-200">{isVrb ? 'Variable' : Math.round(angleDiff) + '°'}</span></div>
            <div className="flex justify-between py-0.5 border-b border-slate-800/60"><span className="text-slate-400">Crosswind:</span><span className={`font-mono font-bold ${s.text}`}>{crosswind !== null ? crosswind + ' KT' : 'N/A'}</span></div>
            <div className="flex justify-between py-0.5 border-b border-slate-800/60"><span className="text-slate-400">{isTailwind ? 'Tailwind:' : 'Headwind:'}</span><span className="font-mono font-semibold text-slate-200">{isVrb ? 'Uncertain' : Math.abs(headwind) + ' KT'}</span></div>
            <div className="flex justify-between py-0.5"><span className="text-slate-400 flex items-center gap-1"><Navigation className="w-3 h-3 text-cyan-400" /> Crab Angle:</span><span className="font-mono font-bold text-cyan-400">{crabAngleDeg !== null ? crabAngleDeg + '°' : 'N/A'}</span></div>
          </div>

          <div className={`rounded-xl p-2.5 border ${s.bg}`}>
            <div className="flex items-center justify-between text-xs font-semibold">
              <span>Aircraft Limit: {maxCrosswindLimitKt} KT</span>
              <span>{crosswind !== null ? Math.round(crosswind / maxCrosswindLimitKt * 100) + '% of Limit' : 'N/A'}</span>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
};