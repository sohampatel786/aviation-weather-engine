import React, { useState, useEffect } from 'react';
import { diversionApi } from '../api/diversionApi';
import { cockpitAudio } from '../utils/cockpitAudio';
import { ShieldAlert, ShieldCheck, AlertTriangle, Compass, Navigation, RefreshCw, ArrowUpRight, Gauge, Radio, Wind } from 'lucide-react';

/**
 * Emergency Diversion & Alternate Airport Recommender
 *
 * Uses the Haversine distance formula + candidate weather evaluations
 * to find and rank the safest alternate landing sites within a specified radius.
 */
export const EmergencyDiversionFinder = ({
  originIcao = 'VIDP',
  aircraftProfileId = 1,
  onSelectAlternate = null,
  className = '',
}) => {
  const [radiusNm, setRadiusNm] = useState(350);
  const [alternates, setAlternates] = useState([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState(null);

  const fetchAlternates = async () => {
    if (!originIcao || !aircraftProfileId) return;
    setLoading(true);
    setError(null);
    try {
      const data = await diversionApi.getAlternates(originIcao, aircraftProfileId, radiusNm);
      setAlternates(data);
      if (data.length > 0) {
        cockpitAudio.playBeep(850, 0.05);
      }
    } catch (err) {
      setError('Unable to fetch diversion candidates.');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchAlternates();
  }, [originIcao, aircraftProfileId, radiusNm]);

  return (
    <div className={`bg-[#0e1627] border border-slate-800 rounded-2xl p-5 shadow-2xl ${className}`}>
      {/* Header */}
      <div className="flex flex-col sm:flex-row sm:items-center justify-between pb-4 mb-4 border-b border-slate-800/80 gap-3">
        <div className="flex items-center gap-2.5">
          <div className="p-2 rounded-xl bg-amber-500/10 border border-amber-500/30 text-amber-400">
            <Radio className="w-5 h-5 animate-pulse" />
          </div>
          <div>
            <h3 className="font-bold text-slate-100 text-sm tracking-wide uppercase font-sans">
              Emergency Diversion & Alternate Recommender
            </h3>
            <p className="text-[11px] text-slate-400 font-mono">
              Geodesic Haversine search centered on {originIcao} ({radiusNm} NM Radius)
            </p>
          </div>
        </div>

        <div className="flex items-center gap-3">
          <div className="flex items-center gap-2 text-xs font-mono">
            <span className="text-slate-400">Radius:</span>
            <input
              type="range"
              min="100"
              max="600"
              step="50"
              value={radiusNm}
              onChange={(e) => setRadiusNm(Number(e.target.value))}
              className="w-24 accent-cyan-400 cursor-pointer"
            />
            <span className="text-cyan-400 font-bold w-12">{radiusNm} NM</span>
          </div>

          <button
            onClick={fetchAlternates}
            disabled={loading}
            className="p-2 rounded-xl bg-slate-900 hover:bg-slate-800 border border-slate-700 text-cyan-400 transition-all cursor-pointer disabled:opacity-50"
            title="Refresh diversion candidates"
          >
            <RefreshCw className={`w-4 h-4 ${loading ? 'animate-spin' : ''}`} />
          </button>
        </div>
      </div>

      {/* Alternates List */}
      {loading ? (
        <div className="py-8 text-center text-slate-400 font-mono text-xs flex items-center justify-center gap-2">
          <RefreshCw className="w-4 h-4 animate-spin text-cyan-400" />
          <span>Scanning surrounding FIRs for safe alternate runways...</span>
        </div>
      ) : error ? (
        <div className="py-6 text-center text-rose-400 text-xs font-mono">{error}</div>
      ) : alternates.length === 0 ? (
        <div className="py-8 text-center text-slate-500 text-xs font-mono">
          No alternate airports found within {radiusNm} NM with registered coordinates.
        </div>
      ) : (
        <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-3">
          {alternates.map((alt, idx) => {
            const isSafe = alt.isSuitable;
            const border = isSafe
              ? 'border-emerald-500/40 bg-emerald-950/20 hover:border-emerald-400'
              : 'border-amber-500/40 bg-amber-950/20 hover:border-amber-400';

            return (
              <div
                key={alt.icaoCode}
                className={`border rounded-xl p-3.5 transition-all shadow-md flex flex-col justify-between ${border}`}
              >
                <div>
                  <div className="flex items-center justify-between pb-2 border-b border-slate-800/80">
                    <div className="flex items-center gap-2">
                      <span className="text-[10px] font-mono font-bold text-slate-500">#{idx + 1}</span>
                      <span className="font-mono font-extrabold text-base text-cyan-400 tracking-wider">
                        {alt.icaoCode}
                      </span>
                    </div>
                    <span
                      className={`px-2 py-0.5 rounded-full text-[10px] font-extrabold border ${
                        isSafe
                          ? 'bg-emerald-500/20 text-emerald-400 border-emerald-500/40'
                          : 'bg-amber-500/20 text-amber-400 border-amber-500/40'
                      }`}
                    >
                      {isSafe ? 'SUITABLE' : 'CAUTION'}
                    </span>
                  </div>

                  <div className="text-xs font-semibold text-slate-200 mt-2 truncate">
                    {alt.airportName}
                  </div>

                  {/* Distance & Bearing Vector */}
                  <div className="flex items-center justify-between mt-2.5 p-2 rounded-lg bg-slate-950/80 border border-slate-800 text-xs font-mono">
                    <div className="flex items-center gap-1 text-slate-300">
                      <Navigation className="w-3.5 h-3.5 text-cyan-400" />
                      <strong className="text-slate-100">{alt.distanceNm} NM</strong>
                    </div>
                    <div className="text-slate-400">
                      Track: <strong className="text-cyan-300">{String(alt.initialBearingDeg).padStart(3, '0')}°</strong>
                    </div>
                  </div>

                  {/* Weather & Runway specs */}
                  <div className="grid grid-cols-2 gap-2 my-2 text-xs font-mono">
                    <div className="bg-slate-900/60 p-2 rounded-lg border border-slate-800/60">
                      <div className="text-[9px] text-slate-400 uppercase flex items-center gap-1">
                        <Wind className="w-3 h-3 text-cyan-400" /> Crosswind
                      </div>
                      <div className="font-bold text-slate-200 mt-0.5">
                        {alt.crosswindKt != null ? `${alt.crosswindKt} KT` : '—'}
                      </div>
                    </div>

                    <div className="bg-slate-900/60 p-2 rounded-lg border border-slate-800/60">
                      <div className="text-[9px] text-slate-400 uppercase flex items-center gap-1">
                        <Gauge className="w-3 h-3 text-cyan-400" /> Runway Margin
                      </div>
                      <div className={`font-bold mt-0.5 ${alt.availableMarginFt > 0 ? 'text-emerald-400' : 'text-rose-400'}`}>
                        {alt.availableMarginFt > 0 ? `+${Math.round(alt.availableMarginFt)} FT` : `${Math.round(alt.availableMarginFt)} FT`}
                      </div>
                    </div>
                  </div>

                  <p className="text-[10px] text-slate-400 bg-slate-950/50 p-2 rounded-lg border border-slate-800/50">
                    {alt.rationale}
                  </p>
                </div>

                {onSelectAlternate && (
                  <button
                    onClick={() => {
                      cockpitAudio.playBeep(900, 0.05);
                      onSelectAlternate(alt.icaoCode);
                    }}
                    className="mt-3 w-full py-1.5 bg-slate-900 hover:bg-slate-800 border border-slate-700 hover:border-cyan-400 text-cyan-300 text-xs font-bold rounded-lg flex items-center justify-center gap-1.5 transition-all cursor-pointer shadow-sm"
                  >
                    <span>Inspect On Weather HUD</span>
                    <ArrowUpRight className="w-3.5 h-3.5" />
                  </button>
                )}
              </div>
            );
          })}
        </div>
      )}
    </div>
  );
};
