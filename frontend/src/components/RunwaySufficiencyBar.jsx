import React from 'react';
import { Gauge, CheckCircle2, AlertTriangle, ShieldAlert, Wind, Thermometer, ArrowUp } from 'lucide-react';

export const RunwaySufficiencyBar = ({
  requiredRunwayLengthFt = 1625,
  availableRunwayLengthFt = 10000,
  elevationFt = 1026,
  temperatureC = 25,
  status = 'SAFE',
  adjustedRunwayRequiredFt = null,
  densityAltitudeFt = null,
  isaDeviationC = null,
  headwindKt = null,
}) => {
  const baseReq = parseFloat(requiredRunwayLengthFt) || 1;
  const avail = parseFloat(availableRunwayLengthFt) || 0;
  const adjReq = adjustedRunwayRequiredFt != null ? parseFloat(adjustedRunwayRequiredFt) : baseReq;
  const da = densityAltitudeFt != null ? parseInt(densityAltitudeFt) : null;
  const isaDev = isaDeviationC != null ? parseFloat(isaDeviationC) : null;
  const hw = headwindKt != null ? parseFloat(headwindKt) : null;

  const marginFt = avail - adjReq;
  const marginPct = adjReq > 0 ? Math.round((marginFt / adjReq) * 100) : 0;

  const dangerous = status === 'DANGEROUS' || status === 'INSUFFICIENT' || marginFt < 0;
  const caution = !dangerous && (status === 'CAUTION' || status === 'MARGINAL' || (marginPct >= 0 && marginPct < 10));

  const s = dangerous
    ? { badge: 'bg-rose-500/20 text-rose-400 border-rose-500/40', text: 'text-rose-400', bar: 'bg-rose-500', card: 'bg-rose-950/20 border-rose-500/30', icon: <ShieldAlert className="w-4 h-4 text-rose-400" />, label: 'INSUFFICIENT RUNWAY' }
    : caution
    ? { badge: 'bg-amber-500/20 text-amber-400 border-amber-500/40', text: 'text-amber-400', bar: 'bg-amber-500', card: 'bg-amber-950/20 border-amber-500/30', icon: <AlertTriangle className="w-4 h-4 text-amber-400" />, label: 'MARGINAL RUNWAY' }
    : { badge: 'bg-emerald-500/20 text-emerald-400 border-emerald-500/40', text: 'text-emerald-400', bar: 'bg-emerald-500', card: 'bg-emerald-950/20 border-emerald-500/30', icon: <CheckCircle2 className="w-4 h-4 text-emerald-400" />, label: 'SUFFICIENT RUNWAY' };

  const pct = Math.min(100, Math.max(5, Math.round((adjReq / Math.max(avail, adjReq * 1.2)) * 100)));
  const basePct = Math.min(100, Math.max(5, Math.round((baseReq / Math.max(avail, baseReq * 1.2)) * 100)));

  return (
    <div className="bg-[#111a2e] border border-slate-800 rounded-2xl p-5 shadow-xl">
      <div className="flex items-center justify-between pb-3 mb-4 border-b border-slate-800/80">
        <div className="flex items-center gap-2"><Gauge className="w-5 h-5 text-cyan-400" />
          <h3 className="font-semibold text-slate-100 text-sm tracking-wide uppercase">Runway Length & Performance Sufficiency</h3>
        </div>
        <span className={`px-2.5 py-1 rounded-full text-xs font-semibold border flex items-center gap-1.5 ${s.badge}`}>
          {s.icon} {s.label}
        </span>
      </div>

      {/* Stats Row */}
      <div className="grid grid-cols-1 sm:grid-cols-4 gap-3 mb-4">
        <div className="bg-slate-900/80 border border-slate-800 rounded-xl p-3">
          <div className="text-[10px] text-slate-400 uppercase tracking-wider mb-1 flex items-center gap-1"><span className="w-3 h-3 bg-slate-600 rounded" /> Available Runway</div>
          <div className="text-lg font-bold text-slate-100 font-mono">{avail.toLocaleString()} <span className="text-xs font-normal text-slate-400">FT</span></div>
        </div>
        <div className="bg-slate-900/80 border border-slate-800 rounded-xl p-3">
          <div className="text-[10px] text-slate-400 uppercase tracking-wider mb-1 flex items-center gap-1"><Gauge className="w-3 h-3 text-slate-500" /> Base Required</div>
          <div className="text-lg font-bold text-slate-300 font-mono">{baseReq.toLocaleString()} <span className="text-xs font-normal text-slate-400">FT</span></div>
        </div>
        <div className="bg-slate-900/80 border border-slate-800 rounded-xl p-3">
          <div className="text-[10px] text-slate-400 uppercase tracking-wider mb-1 flex items-center gap-1"><ArrowUp className="w-3 h-3 text-amber-400" /> Adjusted Required</div>
          <div className={`text-lg font-bold font-mono ${adjReq > baseReq ? 'text-amber-400' : 'text-emerald-400'}`}>{adjReq !== baseReq ? Math.round(adjReq).toLocaleString() : '—'} <span className="text-xs font-normal text-slate-400">FT</span></div>
        </div>
        <div className={`border rounded-xl p-3 ${s.card}`}>
          <div className="text-[10px] text-slate-400 uppercase tracking-wider mb-1">Safety Margin</div>
          <div className={`text-lg font-bold font-mono ${s.text}`}>
            {marginPct > 0 ? '+' : ''}{marginPct}% <span className="text-xs font-normal opacity-80">({marginFt > 0 ? '+' : ''}{marginFt.toLocaleString()} FT)</span>
          </div>
        </div>
      </div>

      {/* Physics Parameters */}
      <div className="grid grid-cols-1 sm:grid-cols-3 gap-3 mb-4 text-xs">
        <div className="bg-slate-900/80 border border-slate-800 rounded-xl p-3">
          <div className="text-[10px] text-slate-400 uppercase tracking-wider mb-1 flex items-center gap-1"><ArrowUp className="w-3 h-3 text-amber-400" /> Density Altitude</div>
          <div className="flex items-center gap-1.5">
            <div className={`font-mono font-bold ${da && da > 3000 ? 'text-amber-400' : 'text-slate-300'}`}>{da ? da.toLocaleString() + ' FT' : '—'}</div>
            {da && da > 3000 && <span className="text-[9px] text-amber-400 bg-amber-950/60 px-1 py-0.5 rounded border border-amber-500/40">HIGH DA</span>}
          </div>
        </div>
        <div className="bg-slate-900/80 border border-slate-800 rounded-xl p-3">
          <div className="text-[10px] text-slate-400 uppercase tracking-wider mb-1 flex items-center gap-1"><Thermometer className="w-3 h-3 text-cyan-400" /> ISA Deviation</div>
          <div className={`font-mono font-bold ${isaDev && isaDev > 0 ? 'text-amber-400' : isaDev && isaDev < 0 ? 'text-cyan-400' : 'text-slate-300'}`}>{isaDev !== null ? (isaDev > 0 ? '+' : '') + isaDev.toFixed(1) + '°C' : '—'}</div>
        </div>
        <div className="bg-slate-900/80 border border-slate-800 rounded-xl p-3">
          <div className="text-[10px] text-slate-400 uppercase tracking-wider mb-1 flex items-center gap-1"><Wind className="w-3 h-3 text-cyan-400" /> Wind Component</div>
          <div className={`font-mono font-bold ${hw && hw > 0 ? 'text-emerald-400' : hw && hw < 0 ? 'text-rose-400' : 'text-slate-300'}`}>{hw !== null ? (hw > 0 ? '+' : '') + Math.round(hw) + ' KT' : '—'} <span className="text-xs font-normal opacity-70 ml-0.5">{hw !== null ? (hw > 0 ? ' Head' : ' Tail') : ''}</span></div>
        </div>
      </div>

      {/* Visual Bar */}
      <div className="space-y-2">
        <div className="flex justify-between text-[10px] text-slate-400 font-mono">
          <span>0 FT</span><span>Base: {baseReq.toLocaleString()} FT</span>{adjReq !== baseReq && <span>Adj: {Math.round(adjReq).toLocaleString()} FT</span>}<span>Total: {avail.toLocaleString()} FT</span>
        </div>
        <div className="relative h-6 bg-slate-950 border border-slate-800 rounded-lg overflow-hidden flex items-center">
          <div className="absolute inset-0 bg-[linear-gradient(90deg,transparent_49%,rgba(255,255,255,0.05)_50%,transparent_51%)] bg-[length:20px_100%]" />
          <div className="h-full bg-slate-600 opacity-50" style={{ width: basePct + '%' }} />
          {adjReq !== baseReq && (
            <div className={`absolute top-0 bottom-0 ${s.bar} opacity-85`} style={{ left: basePct + '%', width: Math.max(0, pct - basePct) + '%' }} />
          )}
          <div className="absolute top-0 bottom-0 w-0.5 bg-white shadow-[0_0_8px_rgba(255,255,255,0.8)] z-10" style={{ left: pct + '%' }} />
        </div>
        <div className="flex items-center justify-between text-[10px] text-slate-400 pt-1">
          <span>Elevation: {elevationFt} FT MSL</span>
          <span>Temp: {temperatureC}°C</span>
        </div>
      </div>
    </div>
  );
};