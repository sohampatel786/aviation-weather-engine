import React, { useState, useEffect } from 'react';
import { aircraftApi } from '../api/aircraftApi';
import { routeApi } from '../api/routeApi';
import { useToast } from './Toast';
import { cockpitAudio } from '../utils/cockpitAudio';
import { Route, Plane, Plus, Trash2, ArrowRight, RefreshCw, ShieldCheck, AlertTriangle, ShieldAlert, Wind, Gauge, Sparkles, Navigation } from 'lucide-react';

const POPULAR_ROUTES = [
  { name: 'India Metro Corridor', icaos: ['VIDP', 'VABB', 'VOBL'] },
  { name: 'South India Coastal', icaos: ['VOBL', 'VOCC', 'VOCH'] },
  { name: 'US Transcontinental', icaos: ['KJFK', 'KORD', 'KDEN', 'KSFO'] },
  { name: 'East Coast Hubs', icaos: ['KATL', 'KJFK', 'KBOS'] },
];

/**
 * Multi-Leg Flight Route Risk Corridor Planner
 * Evaluates weather conditions, crosswind vectors, and runway safety across all legs.
 */
export const RoutePlanner = () => {
  const { showToast } = useToast();
  const [aircraftList, setAircraftList] = useState([]);
  const [selectedAircraftId, setSelectedAircraftId] = useState('');
  const [waypoints, setWaypoints] = useState(['VIDP', 'VABB', 'VOBL']);
  const [newWaypoint, setNewWaypoint] = useState('');
  const [routeResult, setRouteResult] = useState(null);
  const [loading, setLoading] = useState(false);

  useEffect(() => {
    aircraftApi.getAll()
      .then((data) => {
        setAircraftList(data);
        if (data.length > 0) setSelectedAircraftId(data[0].id);
      })
      .catch(() => showToast('Failed to load aircraft profiles', 'error'));
  }, [showToast]);

  const handleAddWaypoint = (e) => {
    e?.preventDefault();
    const code = newWaypoint.trim().toUpperCase();
    if (!code) return;
    if (code.length !== 4) return showToast('ICAO code must be exactly 4 characters (e.g. VIDP).', 'warning');
    setWaypoints((prev) => [...prev, code]);
    setNewWaypoint('');
    cockpitAudio.playBeep(650, 0.03);
  };

  const handleRemoveWaypoint = (index) => {
    if (waypoints.length <= 2) return showToast('Need at least 2 airports for a flight route.', 'warning');
    setWaypoints((prev) => prev.filter((_, i) => i !== index));
    cockpitAudio.playBeep(450, 0.04);
  };

  const handleEvaluateRoute = async () => {
    if (waypoints.length < 2) return showToast('Add at least 2 airport waypoints.', 'warning');
    if (!selectedAircraftId) return showToast('Select an aircraft profile.', 'warning');

    setLoading(true);
    try {
      const result = await routeApi.evaluateRoute(waypoints, Number(selectedAircraftId));
      setRouteResult(result);
      if (result.overallRiskLevel === 'DANGEROUS') {
        cockpitAudio.playWarningAlert();
      } else if (result.overallRiskLevel === 'CAUTION') {
        cockpitAudio.playCautionAlert();
      } else {
        cockpitAudio.playSuccessChime();
      }
      showToast(`Route evaluated: ${result.overallRiskLevel}`, 'success');
    } catch (err) {
      const msg = err.response?.data?.message || err.message || 'Route evaluation failed';
      showToast(`Error: ${msg}`, 'error');
    } finally {
      setLoading(false);
    }
  };

  const getStyle = (level) => {
    if (level === 'DANGEROUS') {
      return {
        banner: 'bg-rose-950/80 border-rose-500 text-rose-300 shadow-rose-950/50',
        badge: 'bg-rose-500/20 text-rose-400 border-rose-500/40',
        icon: <ShieldAlert className="w-6 h-6 text-rose-400" />,
        title: 'UNSAFE FOR ROUTE DISPATCH',
      };
    }
    if (level === 'CAUTION') {
      return {
        banner: 'bg-amber-950/80 border-amber-500 text-amber-300 shadow-amber-950/50',
        badge: 'bg-amber-500/20 text-amber-400 border-amber-500/40',
        icon: <AlertTriangle className="w-6 h-6 text-amber-400" />,
        title: 'CAUTION ADVISED ON FLIGHT CORRIDOR',
      };
    }
    return {
      banner: 'bg-emerald-950/80 border-emerald-500 text-emerald-300 shadow-emerald-950/50',
      badge: 'bg-emerald-500/20 text-emerald-400 border-emerald-500/40',
      icon: <ShieldCheck className="w-6 h-6 text-emerald-400" />,
      title: 'ALL CORRIDORS CLEARED FOR DISPATCH',
    };
  };

  const currentAircraft = aircraftList.find((a) => a.id === Number(selectedAircraftId));

  return (
    <div className="space-y-6">
      {/* Route Builder Card */}
      <div className="bg-[#0e1627] border border-slate-800 rounded-2xl p-5 shadow-2xl relative overflow-hidden">
        <div className="flex flex-col lg:flex-row lg:items-center justify-between gap-4 pb-4 border-b border-slate-800">
          <div>
            <h2 className="text-lg sm:text-xl font-bold text-slate-100 flex items-center gap-2 tracking-wide font-sans">
              <Route className="w-5 h-5 text-cyan-400" /> Multi-Leg Route Risk Corridor Planner
            </h2>
            <p className="text-xs text-slate-400 mt-1">
              Build multi-leg flight corridors and evaluate weather risk at every waypoint simultaneously.
            </p>
          </div>

          <button
            onClick={handleEvaluateRoute}
            disabled={loading}
            className="px-5 py-2.5 bg-gradient-to-r from-cyan-500 via-cyan-400 to-blue-600 hover:from-cyan-400 hover:to-blue-500 text-slate-950 font-extrabold text-sm rounded-xl shadow-lg shadow-cyan-500/20 flex items-center gap-2 disabled:opacity-50 cursor-pointer transition-all active:scale-98"
          >
            <RefreshCw className={`w-4 h-4 ${loading ? 'animate-spin' : ''}`} />
            {loading ? 'Evaluating Legs...' : 'Evaluate Route Risk'}
          </button>
        </div>

        {/* Quick Corridor Presets */}
        <div className="pt-4 pb-2">
          <div className="text-[11px] font-bold text-slate-400 uppercase tracking-wider mb-2 flex items-center gap-1.5">
            <Sparkles className="w-3.5 h-3.5 text-cyan-400" /> Popular Flight Corridors:
          </div>
          <div className="flex flex-wrap gap-2">
            {POPULAR_ROUTES.map((r, i) => (
              <button
                key={i}
                type="button"
                onClick={() => {
                  setWaypoints(r.icaos);
                  cockpitAudio.playBeep(700, 0.03);
                }}
                className="px-3 py-1.5 rounded-xl bg-slate-900 border border-slate-800 hover:border-cyan-500/40 text-xs font-mono text-slate-300 hover:text-white transition-all cursor-pointer flex items-center gap-1.5"
              >
                <span className="font-semibold text-cyan-400">{r.name}</span>
                <span className="text-[10px] text-slate-500">({r.icaos.join(' → ')})</span>
              </button>
            ))}
          </div>
        </div>

        <div className="grid grid-cols-1 lg:grid-cols-12 gap-6 pt-3">
          {/* Waypoint Sequence */}
          <div className="lg:col-span-8 space-y-3">
            <label className="text-xs font-bold text-slate-300 uppercase tracking-wider block">
              Active Waypoints ({waypoints.length} Airports in Sequence)
            </label>

            <div className="flex flex-wrap items-center gap-2.5 p-3.5 bg-slate-950 border border-slate-800 rounded-xl min-h-[60px] shadow-inner">
              {waypoints.map((code, idx) => (
                <React.Fragment key={idx}>
                  <div className="flex items-center gap-2 bg-slate-900 border border-slate-700/80 px-3 py-1.5 rounded-xl shadow-md">
                    <span className="text-[10px] font-mono font-bold text-slate-500">LEG {idx + 1}</span>
                    <span className="font-mono font-extrabold text-sm text-cyan-400 tracking-wider">{code}</span>
                    <button
                      onClick={() => handleRemoveWaypoint(idx)}
                      className="text-slate-500 hover:text-rose-400 p-0.5 transition-colors cursor-pointer"
                      title="Remove airport from route"
                    >
                      <Trash2 className="w-3.5 h-3.5" />
                    </button>
                  </div>
                  {idx < waypoints.length - 1 && (
                    <ArrowRight className="w-4 h-4 text-cyan-500/70 shrink-0 animate-pulse" />
                  )}
                </React.Fragment>
              ))}
            </div>

            <form onSubmit={handleAddWaypoint} className="flex gap-2">
              <input
                type="text"
                placeholder="Add waypoint ICAO (e.g. VABB, VOBL, KATL)..."
                value={newWaypoint}
                onChange={(e) => setNewWaypoint(e.target.value.toUpperCase())}
                className="flex-1 bg-slate-950 border border-slate-800 rounded-xl px-3.5 py-2 text-sm font-mono text-slate-100 placeholder-slate-500 focus:outline-none focus:border-cyan-500 shadow-inner"
                maxLength={4}
              />
              <button
                type="submit"
                className="px-4 py-2 bg-slate-900 hover:bg-slate-800 border border-slate-700 text-slate-200 text-xs font-bold rounded-xl flex items-center gap-1.5 transition-all cursor-pointer shadow-md"
              >
                <Plus className="w-4 h-4 text-cyan-400" /> Add Leg
              </button>
            </form>
          </div>

          {/* Aircraft Selection */}
          <div className="lg:col-span-4 space-y-2">
            <label className="text-xs font-bold text-slate-300 uppercase tracking-wider flex items-center gap-1.5">
              <Plane className="w-3.5 h-3.5 text-cyan-400" /> Assigned Aircraft Profile
            </label>
            <select
              value={selectedAircraftId}
              onChange={(e) => setSelectedAircraftId(e.target.value)}
              className="w-full bg-slate-950 border border-slate-800 rounded-xl px-3.5 py-2.5 text-sm text-slate-100 font-medium focus:outline-none focus:border-cyan-500 cursor-pointer shadow-inner"
            >
              {aircraftList.map((ac) => (
                <option key={ac.id} value={ac.id}>
                  {ac.name} (Max X-Wind: {ac.maxCrosswindKt} KT)
                </option>
              ))}
            </select>
            {currentAircraft && (
              <div className="bg-slate-950/80 border border-slate-800 rounded-xl p-3 text-xs space-y-1.5 text-slate-400 font-mono shadow-inner">
                <div className="flex justify-between">
                  <span>Max Crosswind Limit:</span>
                  <strong className="text-cyan-300">{currentAircraft.maxCrosswindKt} KT</strong>
                </div>
                <div className="flex justify-between">
                  <span>Req Runway Length:</span>
                  <strong className="text-slate-200">{currentAircraft.requiredRunwayLengthFt} FT</strong>
                </div>
                <div className="flex justify-between">
                  <span>Min VFR Visibility:</span>
                  <strong className="text-slate-200">{currentAircraft.minVisibilitySm} SM</strong>
                </div>
              </div>
            )}
          </div>
        </div>
      </div>

      {/* Route Evaluation Results */}
      {routeResult && (
        <div className="space-y-6">
          {(() => {
            const s = getStyle(routeResult.overallRiskLevel);
            return (
              <div className={`border rounded-2xl p-5 shadow-2xl flex flex-col sm:flex-row items-start sm:items-center justify-between gap-4 ${s.banner}`}>
                <div className="flex items-center gap-4">
                  <div className="p-3 rounded-xl bg-black/40 backdrop-blur-sm border border-white/10 shadow-inner">
                    {s.icon}
                  </div>
                  <div>
                    <h3 className="text-lg font-bold tracking-wide text-white">{s.title}</h3>
                    <p className="text-xs text-slate-300 mt-1">
                      Aircraft: <strong className="text-white">{routeResult.aircraftName}</strong> | {routeResult.routeSummary}
                    </p>
                  </div>
                </div>
                <span className={`px-3 py-1 rounded-full text-xs font-extrabold border ${s.badge}`}>
                  {routeResult.overallRiskLevel}
                </span>
              </div>
            );
          })()}

          {/* Leg-by-Leg Cards */}
          <div className="space-y-3">
            <h3 className="text-sm font-bold text-slate-300 uppercase tracking-wider font-sans">
              Leg-by-Leg Aerodynamic Breakdown ({routeResult.legEvaluations?.length || 0} Waypoints)
            </h3>
            <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-4">
              {routeResult.legEvaluations?.map((leg, idx) => {
                const isDangerous =
                  leg.crosswindStatus === 'DANGEROUS' ||
                  leg.runwaySufficiencyStatus === 'DANGEROUS' ||
                  leg.runwaySufficiencyStatus === 'INSUFFICIENT';
                const isCaution =
                  (leg.crosswindStatus === 'CAUTION' ||
                    leg.crosswindStatus === 'UNCERTAIN' ||
                    leg.runwaySufficiencyStatus === 'CAUTION' ||
                    leg.runwaySufficiencyStatus === 'MARGINAL') &&
                  !isDangerous;

                const border = isDangerous
                  ? 'border-rose-500/60 bg-rose-950/25 shadow-rose-950/40'
                  : isCaution
                  ? 'border-amber-500/60 bg-amber-950/25 shadow-amber-950/40'
                  : 'border-slate-800 bg-[#0e1627]';

                return (
                  <div key={idx} className={`border rounded-2xl p-4 shadow-xl flex flex-col justify-between ${border}`}>
                    <div>
                      <div className="flex items-center justify-between pb-2 border-b border-slate-800">
                        <div className="flex items-center gap-2">
                          <span className="text-xs font-mono font-bold text-slate-500">LEG {idx + 1}</span>
                          <span className="font-mono font-extrabold text-base text-cyan-400 tracking-wider">
                            {leg.icaoCode}
                          </span>
                        </div>
                        <span
                          className={`px-2 py-0.5 rounded-full text-[10px] font-extrabold border ${
                            isDangerous
                              ? 'bg-rose-500/20 text-rose-400 border-rose-500/40'
                              : isCaution
                              ? 'bg-amber-500/20 text-amber-400 border-amber-500/40'
                              : 'bg-emerald-500/20 text-emerald-400 border-emerald-500/40'
                          }`}
                        >
                          {isDangerous ? 'DANGEROUS' : isCaution ? 'CAUTION' : 'SAFE'}
                        </span>
                      </div>
                      <div className="text-xs font-semibold text-slate-300 mt-2 truncate">
                        {leg.airportName || 'Airport'}
                      </div>

                      {/* Crosswind and Runway stats */}
                      <div className="grid grid-cols-2 gap-2 my-3 text-xs font-mono">
                        <div className="bg-slate-950/80 border border-slate-800 p-2.5 rounded-xl shadow-inner">
                          <div className="text-[10px] text-slate-400 uppercase flex items-center gap-1">
                            <Wind className="w-3 h-3 text-cyan-400" /> Crosswind
                          </div>
                          <div className="text-sm font-bold text-slate-100 mt-1">
                            {leg.crosswindKt != null ? `${leg.crosswindKt} KT` : 'N/A'}
                          </div>
                          <div className="text-[10px] text-slate-400 truncate mt-0.5">{leg.crosswindStatus}</div>
                        </div>

                        <div className="bg-slate-950/80 border border-slate-800 p-2.5 rounded-xl shadow-inner">
                          <div className="text-[10px] text-slate-400 uppercase flex items-center gap-1">
                            <Gauge className="w-3 h-3 text-cyan-400" /> Runway
                          </div>
                          <div className="text-sm font-bold text-slate-100 mt-1 truncate">
                            {leg.runwaySufficiencyStatus}
                          </div>
                          <div className="text-[10px] text-slate-400 mt-0.5">
                            {leg.weather?.tempC != null ? `${leg.weather.tempC}°C` : '—'}
                          </div>
                        </div>
                      </div>

                      {leg.reasons && (
                        <p className="text-[11px] font-mono text-slate-300 bg-slate-950/80 p-2 rounded-xl border border-slate-800/80">
                          {leg.reasons}
                        </p>
                      )}
                    </div>

                    <div className="text-[10px] font-mono text-slate-400 pt-2.5 mt-3 border-t border-slate-800/60 flex justify-between">
                      <span className="text-cyan-400">{leg.liveDataUsed ? '● Live NOAA Feed' : '○ Database Cache'}</span>
                      <span>{leg.weather?.visibilitySm || 10} SM VIS</span>
                    </div>
                  </div>
                );
              })}
            </div>
          </div>
        </div>
      )}
    </div>
  );
};
