import React from 'react';
import { Cloud, Droplets, Thermometer, Wind, Sun, AlertTriangle, Wifi, Database, HelpCircle } from 'lucide-react';

export const MetarDecoderCard = ({
  weather = null,
  liveDataUsed = false,
  rawMetar = null,
  className = '',
}) => {
  if (!weather) {
    return (
      <div className={`bg-slate-900/80 border border-slate-800 rounded-xl p-4 ${className}`}>
        <div className="flex items-center justify-center py-8 text-slate-500">
          <div className="text-center">
            <Wifi className="w-10 h-10 mx-auto mb-2 opacity-40" />
            <p className="text-sm">No weather data</p>
            <p className="text-xs text-slate-600">Select airport and aircraft to evaluate</p>
          </div>
        </div>
      </div>
    );
  }

  // Determine flight category
  const getFlightCategory = () => {
    if (!weather) return { cat: 'UNKNOWN', color: 'text-slate-400', bg: 'bg-slate-800', icon: HelpCircle };

    let ceilingFt = 99999;
    if (weather.cloudLayers?.length) {
      for (const layer of weather.cloudLayers) {
        if (['BKN', 'OVC'].includes(layer.cover) && layer.baseFt > 0) {
          ceilingFt = Math.min(ceilingFt, layer.baseFt * 100);
        }
      }
    }
    const vis = weather.visibilitySm || 99;

    if (ceilingFt > 3000 && vis > 5) return { cat: 'VFR', color: 'text-emerald-400', bg: 'bg-emerald-950/60', icon: Sun };
    if (ceilingFt >= 1000 && ceilingFt <= 3000 && vis >= 3 && vis <= 5) return { cat: 'MVFR', color: 'text-cyan-400', bg: 'bg-cyan-950/60', icon: Cloud };
    if (ceilingFt >= 500 && ceilingFt < 1000 && vis >= 1 && vis < 3) return { cat: 'IFR', color: 'text-amber-400', bg: 'bg-amber-950/60', icon: Cloud };
    if (ceilingFt < 500 || vis < 1) return { cat: 'LIFR', color: 'text-rose-400', bg: 'bg-rose-950/60', icon: AlertTriangle };
    return { cat: 'UNKNOWN', color: 'text-slate-400', bg: 'bg-slate-800', icon: HelpCircle };
  };

  const fmtVis = (v) => (!v || v >= 10 ? '10+ SM' : `${v} SM`);
  const fmtTemp = (t) => (t === null ? '—' : (t >= 0 ? `+${t}°C` : `${t}°C`));

  const cat = getFlightCategory();
  const CatIcon = cat.icon;

  return (
    <div className={`bg-slate-900/80 border border-slate-800 rounded-xl p-4 space-y-3 ${className}`}>
      {/* Header */}
      <div className="flex items-center justify-between">
        <div className="flex items-center gap-2">
          <CatIcon className={`w-5 h-5 ${cat.color}`} />
          <h3 className="font-semibold text-slate-100 text-sm tracking-wide uppercase">Decoded METAR</h3>
        </div>
        <div className="flex items-center gap-2">
          <span className={`px-2.5 py-1 rounded-full text-xs font-bold border ${cat.bg}`}>{cat.cat}</span>
          <span className={`px-2 py-1 rounded-full text-xs font-medium flex items-center gap-1 ${
            liveDataUsed ? 'bg-cyan-950/60 text-cyan-400 border border-cyan-500/40' : 'bg-slate-800 text-slate-400 border border-slate-700'
          }`}>
            {liveDataUsed ? <><Wifi className="w-3 h-3" /> Live NOAA</> : <><Database className="w-3 h-3" /> Historical</>}
          </span>
        </div>
      </div>

      {/* Raw METAR */}
      {rawMetar && (
        <div className="bg-slate-950 border border-slate-800 rounded-lg p-3 font-mono text-xs text-slate-300 overflow-x-auto whitespace-nowrap">
          {rawMetar}
        </div>
      )}

      {/* Main Grid */}
      <div className="grid grid-cols-2 md:grid-cols-4 gap-3">
        <div className="bg-slate-950/80 border border-slate-800 rounded-lg p-3">
          <div className="flex items-center gap-1.5 text-xs text-slate-400 mb-1"><Wind className="w-3.5 h-3.5" /> WIND</div>
          <div className="font-mono text-sm text-slate-100">
            {weather.windDirection === 'VRB'
              ? `VRB ${weather.windSpeedKt}KT`
              : `${String(weather.windDirection || 0).padStart(3, '0')}° @ ${weather.windSpeedKt}KT`}
          </div>
          {weather.gustSpeedKt && <div className="text-xs text-amber-400 font-mono mt-0.5">GUST {weather.gustSpeedKt}KT</div>}
        </div>

        <div className="bg-slate-950/80 border border-slate-800 rounded-lg p-3">
          <div className="flex items-center gap-1.5 text-xs text-slate-400 mb-1"><Droplets className="w-3.5 h-3.5" /> VISIBILITY</div>
          <div className="font-mono text-sm text-slate-100">{fmtVis(weather.visibilitySm)}</div>
        </div>

        <div className="bg-slate-950/80 border border-slate-800 rounded-lg p-3">
          <div className="flex items-center gap-1.5 text-xs text-slate-400 mb-1"><Thermometer className="w-3.5 h-3.5" /> TEMP / DEW</div>
          <div className="font-mono text-sm text-slate-100">{fmtTemp(weather.tempC)} / {fmtTemp(weather.dewpointC)}</div>
        </div>

        <div className="bg-slate-950/80 border border-slate-800 rounded-lg p-3">
          <div className="flex items-center gap-1.5 text-xs text-slate-400 mb-1"><Sun className="w-3.5 h-3.5" /> ALTIMETER</div>
          <div className="font-mono text-sm text-slate-100">{weather.altimeterInHg ? weather.altimeterInHg.toFixed(2) : '—'} inHg</div>
        </div>
      </div>

      {/* Cloud Layers */}
      {weather.cloudLayers?.length && (
        <div className="bg-slate-950/80 border border-slate-800 rounded-lg p-3">
          <div className="flex items-center gap-1.5 text-xs text-slate-400 mb-2"><Cloud className="w-3.5 h-3.5" /> CLOUD LAYERS</div>
          <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-2">
            {weather.cloudLayers.map((layer, i) => (
              <div key={i} className="flex items-center justify-between text-xs">
                <span className="font-mono text-cyan-400">
                  {layer.cover} {layer.baseFt ? String(layer.baseFt).padStart(3, '0') : ''}
                  {layer.modifier && <span className="text-amber-400 ml-1">{layer.modifier}</span>}
                </span>
              </div>
            ))}
          </div>
        </div>
      )}

      {/* Timestamp */}
      {weather.timestamp && (
        <div className="text-xs text-slate-500 text-right pt-1 border-t border-slate-800/50">
          Observed: {new Date(weather.timestamp).toLocaleString('en-US', {
            month: 'short', day: 'numeric', hour: '2-digit', minute: '2-digit', timeZone: 'UTC', hour12: false
          })} UTC
        </div>
      )}
    </div>
  );
};