import React, { useState, useEffect } from 'react';
import { aircraftApi } from '../api/aircraftApi';
import { routeApi } from '../api/routeApi';
import { useToast } from './Toast';
import { Route, Plane, Plus, Trash2, ArrowRight, RefreshCw, ShieldCheck, AlertTriangle, ShieldAlert, Wind, Gauge } from 'lucide-react';

export const RoutePlanner = () => {
  const { showToast } = useToast();
  const [aircraftList, setAircraftList] = useState([]);
  const [selectedAircraftId, setSelectedAircraftId] = useState('');
  const [waypoints, setWaypoints] = useState(['VIDP', 'VABB', 'VOBL']);
  const [newWaypoint, setNewWaypoint] = useState('');
  const [routeResult, setRouteResult] = useState(null);
  const [loading, setLoading] = useState(false);

  useEffect(() => {
    aircraftApi.getAll().then((data) => {
      setAircraftList(data);
      if (data.length > 0) setSelectedAircraftId(data[0].id);
    }).catch(() => showToast('Failed to load aircraft profiles', 'error'));
  }, [showToast]);

  const handleAddWaypoint = (e) => {
    e?.preventDefault();
    const code = newWaypoint.trim().toUpperCase();
    if (!code) return;
    if (code.length < 3 || code.length > 4) return showToast('ICAO code must be 3-4 characters.', 'warning');
    setWaypoints((prev) => [...prev, code]);
    setNewWaypoint('');
  };

  const handleRemoveWaypoint = (index) => {
    if (waypoints.length <= 2) return showToast('Need at least 2 airports for a route.', 'warning');
    setWaypoints((prev) => prev.filter((_, i) => i !== index));
  };

  const handleEvaluateRoute = async () => {
    if (waypoints.length < 2) return showToast('Add at least 2 waypoints.', 'warning');
    if (!selectedAircraftId) return showToast('Select an aircraft profile.', 'warning');

    setLoading(true);
    try {
      const result = await routeApi.evaluateRoute(waypoints, Number(selectedAircraftId));
      setRouteResult(result);
      showToast(`Route evaluated: ${result.overallRiskLevel}`, 'success');
    } catch (err) {
      const msg = err.response?.data?.message || err.message || 'Route evaluation failed';
      showToast(`Error: ${msg}`, 'error');
    } finally {
      setLoading(false);
    }
  };

  const getStyle = (level) => {
    if (level === 'DANGEROUS') return { banner: 'bg-rose-950/80 border-rose-500', badge: 'bg-rose-500/20 text-rose-400', icon: <ShieldAlert className="w-6 h-6 text-rose-400" />, title: 'DANGEROUS ROUTE' };
    if (level === 'CAUTION') return { banner: 'bg-amber-950/80 border-amber-500', badge: 'bg-amber-500/20 text-amber-400', icon: <AlertTriangle className="w-6 h-6 text-amber-400" />, title: 'CAUTION ADVISED' };
    return { banner: 'bg-emerald-950/80 border-emerald-500', badge: 'bg-emerald-500/20 text-emerald-400', icon: <ShieldCheck className="w-6 h-6 text-emerald-400" />, title: 'ROUTE SUITABLE FOR DISPATCH' };
  };

  const currentAircraft = aircraftList.find((a) => a.id === Number(selectedAircraftId));

  return (
    <div className="space-y-6">
      {/* Builder Card */}
      <div className="bg-[#111a2e] border border-slate-800 rounded-2xl p-5 shadow-xl">
        <div className="flex flex-col lg:flex-row lg:items-center justify-between gap-4 pb-4 border-b border-slate-800">
          <div>
            <h2 className="text-xl font-bold text-slate-100 flex items-center gap-2"><Route className="w-5 h-5 text-cyan-400" /> Multi-Leg Route Risk Planner</h2>
            <p className="text-xs text-slate-400 mt-1">Build multi-leg flight corridors and evaluate weather risk at every waypoint simultaneously.</p>
          </div>
          <button onClick={handleEvaluateRoute} disabled={loading} className="px-5 py-2.5 bg-gradient-to-r from-cyan-500 to-blue-600 text-slate-950 font-bold text-sm rounded-xl shadow-lg flex items-center gap-2 disabled:opacity-50">
            <RefreshCw className={`w-4 h-4 ${loading ? 'animate-spin' : ''}`} /> {loading ? 'Evaluating...' : 'Evaluate Route'}
          </button>
        </div>

        <div className="grid grid-cols-1 lg:grid-cols-12 gap-6 pt-5">
          {/* Waypoint List */}
          <div className="lg:col-span-8 space-y-3">
            <label className="text-xs font-semibold text-slate-300 uppercase tracking-wider block">Flight Waypoints ({waypoints.length} Airports)</label>

            <div className="flex flex-wrap items-center gap-2 p-3 bg-slate-900/80 border border-slate-800 rounded-xl min-h-[56px]">
              {waypoints.map((code, idx) => (
                <React.Fragment key={idx}>
                  <div className="flex items-center gap-2 bg-slate-950 border border-slate-700 px-3 py-1.5 rounded-lg">
                    <span className="text-[10px] font-mono text-slate-500">#{idx + 1}</span>
                    <span className="font-mono font-bold text-sm text-cyan-400">{code}</span>
                    <button onClick={() => handleRemoveWaypoint(idx)} className="text-slate-500 hover:text-rose-400 p-0.5"><Trash2 className="w-3.5 h-3.5" /></button>
                  </div>
                  {idx < waypoints.length - 1 && <ArrowRight className="w-4 h-4 text-slate-600 shrink-0" />}
                </React.Fragment>
              ))}
            </div>

            <form onSubmit={handleAddWaypoint} className="flex gap-2">
              <input type="text" placeholder="Next ICAO (e.g. VIDP, VABB)..." value={newWaypoint} onChange={(e) => setNewWaypoint(e.target.value.toUpperCase())} className="flex-1 bg-slate-900 border border-slate-800 rounded-xl px-3.5 py-2 text-sm font-mono text-slate-100 placeholder-slate-500 focus:outline-none focus:border-cyan-500" maxLength={4} />
              <button type="submit" className="px-4 py-2 bg-slate-800 hover:bg-slate-700 border border-slate-700 text-slate-200 text-xs font-semibold rounded-xl flex items-center gap-1.5"><Plus className="w-4 h-4" /> Add Leg</button>
            </form>
          </div>

          {/* Aircraft Selector */}
          <div className="lg:col-span-4 space-y-2">
            <label className="text-xs font-semibold text-slate-300 uppercase tracking-wider flex items-center gap-1.5"><Plane className="w-3.5 h-3.5 text-cyan-400" /> Aircraft Profile</label>
            <select value={selectedAircraftId} onChange={(e) => setSelectedAircraftId(e.target.value)} className="w-full bg-slate-900 border border-slate-800 rounded-xl px-3.5 py-2.5 text-sm text-slate-100 font-medium focus:outline-none focus:border-cyan-500">
              {aircraftList.map((ac) => <option key={ac.id} value={ac.id}>{ac.name}</option>)}
            </select>
            {currentAircraft && (
              <div className="bg-slate-900/60 border border-slate-800 rounded-xl p-3 text-xs space-y-1 text-slate-400">
                <div className="flex justify-between"><span>Max Crosswind:</span><strong className="text-slate-200 font-mono">{currentAircraft.maxCrosswindKt} KT</strong></div>
                <div className="flex justify-between"><span>Runway Req:</span><strong className="text-slate-200 font-mono">{currentAircraft.requiredRunwayLengthFt} FT</strong></div>
              </div>
            )}
          </div>
        </div>
      </div>

      {/* Results */}
      {routeResult && (
        <div className="space-y-6">
          {(() => {
            const s = getStyle(routeResult.overallRiskLevel);
            return (
              <div className={`border rounded-2xl p-5 shadow-xl flex items-center justify-between gap-4 ${s.banner} text-slate-300`}>
                <div className="flex items-center gap-4">
                  <div className="p-2.5 rounded-xl bg-black/30">{s.icon}</div>
                  <div>
                    <h3 className="text-lg font-bold">{s.title}</h3>
                    <p className="text-xs text-slate-300 mt-1">Aircraft: <strong className="text-white">{routeResult.aircraftName}</strong> | {routeResult.routeSummary}</p>
                  </div>
                </div>
              </div>
            );
          })()}

          <div className="space-y-3">
            <h3 className="text-sm font-semibold text-slate-300 uppercase tracking-wider">Leg-by-Leg Breakdown ({routeResult.legEvaluations?.length || 0} Airports)</h3>
            <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-4">
              {routeResult.legEvaluations?.map((leg, idx) => {
                const isDangerous = leg.crosswindStatus === 'DANGEROUS' || leg.runwaySufficiencyStatus === 'DANGEROUS' || leg.runwaySufficiencyStatus === 'INSUFFICIENT';
                const isCaution = (leg.crosswindStatus === 'CAUTION' || leg.crosswindStatus === 'UNCERTAIN' || leg.runwaySufficiencyStatus === 'CAUTION' || leg.runwaySufficiencyStatus === 'MARGINAL') && !isDangerous;
                const border = isDangerous ? 'border-rose-500/60 bg-rose-950/20' : isCaution ? 'border-amber-500/60 bg-amber-950/20' : 'border-slate-800';

                return (
                  <div key={idx} className={`border rounded-2xl p-4 shadow-lg flex flex-col justify-between ${border}`}>
                    <div>
                      <div className="flex items-center justify-between pb-2 border-b border-slate-800">
                        <div className="flex items-center gap-2"><span className="text-xs font-mono text-slate-500">LEG {idx + 1}</span><span className="font-mono font-bold text-base text-cyan-400">{leg.icaoCode}</span></div>
                        <span className={`px-2 py-0.5 rounded-full text-[10px] font-bold border ${isDangerous ? 'bg-rose-500/20 text-rose-400' : isCaution ? 'bg-amber-500/20 text-amber-400' : 'bg-emerald-500/20 text-emerald-400'}`}>{isDangerous ? 'DANGEROUS' : isCaution ? 'CAUTION' : 'SAFE'}</span>
                      </div>
                      <div className="text-xs font-medium text-slate-300 mt-2 truncate">{leg.airportName || 'Airport'}</div>

                      <div className="grid grid-cols-2 gap-2 my-3 text-xs">
                        <div className="bg-slate-900/80 border border-slate-800 p-2 rounded-lg">
                          <div className="text-[10px] text-slate-400 uppercase flex items-center gap-1"><Wind className="w-3 h-3 text-cyan-400" /> Crosswind</div>
                          <div className="font-mono font-semibold text-slate-100 mt-1">{leg.crosswindKt != null ? leg.crosswindKt + ' KT' : 'N/A'}</div>
                          <div className="text-[10px] text-slate-400 truncate">{leg.crosswindStatus}</div>
                        </div>
                        <div className="bg-slate-900/80 border border-slate-800 p-2 rounded-lg">
                          <div className="text-[10px] text-slate-400 uppercase flex items-center gap-1"><Gauge className="w-3 h-3 text-cyan-400" /> Runway</div>
                          <div className="font-mono font-semibold text-slate-100 mt-1 truncate">{leg.runwaySufficiencyStatus}</div>
                          <div className="text-[10px] text-slate-400">{leg.weather?.tempC != null ? leg.weather.tempC + '°C' : ''}</div>
                        </div>
                      </div>

                      {leg.reasons && <p className="text-[11px] text-slate-400 bg-slate-950/60 p-2 rounded-lg border border-slate-800/80">{leg.reasons}</p>}
                    </div>
                    <div className="text-[10px] text-slate-500 pt-2 mt-2 border-t border-slate-800/50 flex justify-between">
                      <span>{leg.liveDataUsed ? 'Live NOAA' : 'Cached'}</span>
                      <span className="font-mono">{leg.weather?.visibilitySm || 10} SM VIS</span>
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