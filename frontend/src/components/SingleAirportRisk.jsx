import React, { useState, useEffect } from 'react';
import { airportApi } from '../api/airportApi';
import { aircraftApi } from '../api/aircraftApi';
import { riskApi } from '../api/riskApi';
import { RunwayCompass } from './RunwayCompass';
import { RunwaySufficiencyBar } from './RunwaySufficiencyBar';
import { MetarDecoderCard } from './MetarDecoderCard';
import { FlightDispatchBriefing } from './FlightDispatchBriefing';
import { useToast } from './Toast';
import { Plane, Search, RefreshCw, AlertTriangle, ShieldCheck, ShieldAlert, Navigation, FileText } from 'lucide-react';

const QUICK_AIRPORTS = ['VIDP', 'VABB', 'VOBL', 'KATL', 'KJFK', 'KORD', 'KDEN'];

/**
 * Main Weather HUD component.
 * Allows selecting an airport + aircraft profile, fetching live NOAA METAR,
 * and displaying crosswind vector analysis, runway sufficiency, and physics metrics.
 */
export const SingleAirportRisk = () => {
  const { showToast } = useToast();
  const [airports, setAirports] = useState([]);
  const [aircraftList, setAircraftList] = useState([]);
  const [selectedIcao, setSelectedIcao] = useState('VIDP');
  const [customIcao, setCustomIcao] = useState('');
  const [selectedAircraftId, setSelectedAircraftId] = useState('');
  const [evaluationResult, setEvaluationResult] = useState(null);
  const [loading, setLoading] = useState(false);
  const [isBriefingOpen, setIsBriefingOpen] = useState(false);

  // Load airports and aircraft profiles on mount, then auto-evaluate VIDP
  useEffect(() => {
    Promise.all([airportApi.getAll(), aircraftApi.getAll()])
      .then(([airportsData, aircraftData]) => {
        setAirports(airportsData);
        setAircraftList(aircraftData);

        if (aircraftData.length > 0) {
          const defaultAircraftId = aircraftData[0].id;
          setSelectedAircraftId(defaultAircraftId);
          // Auto-evaluate default airport (VIDP) on initial load
          handleEvaluate('VIDP', defaultAircraftId);
        }
      })
      .catch(() => showToast('Failed to load initial airport database', 'error'));
  }, []);

  // Perform risk evaluation
  const handleEvaluate = async (targetIcao = null, targetAircraftId = null) => {
    const icao = (targetIcao || customIcao.trim() || selectedIcao).toUpperCase();
    const aircraftId = targetAircraftId || selectedAircraftId;

    if (!icao) return showToast('Please enter an airport ICAO code.', 'warning');
    if (!aircraftId) return showToast('Please select an aircraft profile.', 'warning');

    setLoading(true);
    try {
      const result = await riskApi.evaluatePost(icao, Number(aircraftId));
      setEvaluationResult(result);
      showToast(`Evaluated ${icao} (${result.liveDataUsed ? 'Live NOAA' : 'Database Cache'})`, 'success');
    } catch (err) {
      const msg = err.response?.data?.message || err.message || 'Failed to evaluate risk';
      showToast(`Error evaluating ${icao}: ${msg}`, 'error');
    } finally {
      setLoading(false);
    }
  };

  const currentAircraft = aircraftList.find((a) => a.id === Number(selectedAircraftId)) || aircraftList[0];
  const currentAirport = airports.find((a) => a.icaoCode === (customIcao.trim() || selectedIcao).toUpperCase());

  // Determine overall status banner style and message
  const getOverallStatus = () => {
    if (!evaluationResult) return null;
    const { crosswindStatus: cw, runwaySufficiencyStatus: rwy } = evaluationResult;
    const isDangerous = cw === 'DANGEROUS' || rwy === 'DANGEROUS' || rwy === 'INSUFFICIENT';
    const isCaution = cw === 'CAUTION' || cw === 'UNCERTAIN' || rwy === 'CAUTION' || rwy === 'MARGINAL';

    if (isDangerous) {
      return {
        level: 'DANGEROUS',
        theme: 'bg-rose-950/80 border-rose-500 text-rose-300',
        badge: 'bg-rose-500/20 text-rose-400 border-rose-500/40',
        icon: <ShieldAlert className="w-6 h-6 text-rose-400" />,
        desc: 'Flight operations unsafe due to excessive crosswind or insufficient runway length.',
      };
    }
    if (isCaution) {
      return {
        level: 'CAUTION',
        theme: 'bg-amber-950/80 border-amber-500 text-amber-300',
        badge: 'bg-amber-500/20 text-amber-400 border-amber-500/40',
        icon: <AlertTriangle className="w-6 h-6 text-amber-400" />,
        desc: 'Caution advised. Elevated crosswind or marginal runway safety buffer.',
      };
    }
    return {
      level: 'SAFE',
      theme: 'bg-emerald-950/80 border-emerald-500 text-emerald-300',
      badge: 'bg-emerald-500/20 text-emerald-400 border-emerald-500/40',
      icon: <ShieldCheck className="w-6 h-6 text-emerald-400" />,
      desc: 'All weather parameters and runway buffers are within safe operating limits.',
    };
  };

  const overall = getOverallStatus();

  return (
    <div className="space-y-6">
      {/* Control Card */}
      <div className="bg-[#111a2e] border border-slate-800 rounded-2xl p-5 shadow-xl">
        <div className="flex flex-col lg:flex-row lg:items-center justify-between gap-4 pb-4 border-b border-slate-800">
          <div>
            <h2 className="text-xl font-bold text-slate-100 flex items-center gap-2">
              <Navigation className="w-5 h-5 text-cyan-400" />
              Live Aviation Weather & Crosswind Risk Inspector
            </h2>
            <p className="text-xs text-slate-400 mt-1">
              Select an airport & aircraft profile to parse real-time NOAA METAR reports and calculate physics metrics.
            </p>
          </div>

          <div className="flex flex-wrap items-center gap-2">
            {evaluationResult && (
              <button
                onClick={() => setIsBriefingOpen(true)}
                className="px-4 py-2.5 bg-slate-800 hover:bg-slate-700 text-cyan-300 border border-cyan-500/30 text-xs font-bold rounded-xl flex items-center gap-1.5"
              >
                <FileText className="w-4 h-4 text-cyan-400" /> Dispatch Briefing
              </button>
            )}

            <button
              onClick={() => handleEvaluate()}
              disabled={loading}
              className="px-5 py-2.5 bg-gradient-to-r from-cyan-500 to-blue-600 hover:from-cyan-400 hover:to-blue-500 text-slate-950 font-bold text-sm rounded-xl shadow-lg flex items-center gap-2 disabled:opacity-50 cursor-pointer"
            >
              <RefreshCw className={`w-4 h-4 ${loading ? 'animate-spin' : ''}`} />
              {loading ? 'Evaluating...' : 'Evaluate Live Risk'}
            </button>
          </div>
        </div>

        {/* Airport & Aircraft Selector Grid */}
        <div className="grid grid-cols-1 md:grid-cols-12 gap-4 pt-4">
          <div className="md:col-span-6 space-y-2">
            <label className="text-xs font-semibold text-slate-300 uppercase tracking-wider">Quick Select Airport</label>
            <div className="flex flex-wrap gap-1.5">
              {QUICK_AIRPORTS.map((icao) => (
                <button
                  key={icao}
                  type="button"
                  onClick={() => {
                    setSelectedIcao(icao);
                    setCustomIcao('');
                    handleEvaluate(icao);
                  }}
                  className={`px-3 py-1.5 rounded-lg text-xs font-mono font-bold transition-all cursor-pointer ${
                    selectedIcao === icao && !customIcao
                      ? 'bg-cyan-500 text-slate-950 shadow-md shadow-cyan-500/20'
                      : 'bg-slate-900 border border-slate-800 text-slate-300 hover:border-slate-700'
                  }`}
                >
                  {icao}
                </button>
              ))}
            </div>

            <div className="relative mt-2">
              <input
                type="text"
                placeholder="Or enter any 4-letter ICAO (e.g. VIDP, VABB, VOBL, KJFK)..."
                value={customIcao}
                onChange={(e) => setCustomIcao(e.target.value.toUpperCase())}
                onKeyDown={(e) => e.key === 'Enter' && handleEvaluate()}
                className="w-full bg-slate-900 border border-slate-800 rounded-xl px-3.5 py-2 text-sm font-mono text-slate-100 placeholder-slate-500 focus:outline-none focus:border-cyan-500"
                maxLength={4}
              />
              <Search className="w-4 h-4 text-slate-500 absolute right-3 top-2.5 pointer-events-none" />
            </div>
          </div>

          <div className="md:col-span-6 space-y-2">
            <label className="text-xs font-semibold text-slate-300 uppercase tracking-wider flex items-center gap-1.5">
              <Plane className="w-3.5 h-3.5 text-cyan-400" /> Aircraft Profile
            </label>
            <select
              value={selectedAircraftId}
              onChange={(e) => {
                setSelectedAircraftId(e.target.value);
                handleEvaluate(null, e.target.value);
              }}
              className="w-full bg-slate-900 border border-slate-800 rounded-xl px-3.5 py-2.5 text-sm text-slate-100 font-medium focus:outline-none focus:border-cyan-500 cursor-pointer"
            >
              {aircraftList.map((ac) => (
                <option key={ac.id} value={ac.id}>
                  {ac.name} (Max X-Wind: {ac.maxCrosswindKt} KT | Req Runway: {ac.requiredRunwayLengthFt} FT)
                </option>
              ))}
            </select>

            {currentAircraft && (
              <div className="flex items-center gap-3 text-xs text-slate-400 pt-1 font-mono">
                <span>Limit: <strong className="text-slate-200">{currentAircraft.maxCrosswindKt} KT</strong></span>
                <span>•</span>
                <span>Runway: <strong className="text-slate-200">{currentAircraft.requiredRunwayLengthFt} FT</strong></span>
                <span>•</span>
                <span>Min Vis: <strong className="text-slate-200">{currentAircraft.minVisibilitySm} SM</strong></span>
              </div>
            )}
          </div>
        </div>
      </div>

      {/* Evaluation Results */}
      {evaluationResult ? (
        <div className="space-y-6">
          {/* Status Banner */}
          {overall && (
            <div className={`border rounded-2xl p-5 shadow-xl flex flex-col md:flex-row md:items-center justify-between gap-4 ${overall.theme}`}>
              <div className="flex items-start gap-4">
                <div className="p-2 rounded-xl bg-black/30 backdrop-blur-sm">{overall.icon}</div>
                <div>
                  <div className="flex items-center gap-2.5">
                    <h3 className="text-lg font-bold tracking-wide">
                      {evaluationResult.icaoCode} — {evaluationResult.airportName || 'Airport Assessment'}
                    </h3>
                    <span className={`px-3 py-0.5 rounded-full text-xs font-bold border ${overall.badge}`}>{overall.level}</span>
                  </div>
                  <p className="text-xs text-slate-300 mt-1">
                    Aircraft: <strong className="text-white">{evaluationResult.aircraftName}</strong> | {overall.desc}
                  </p>
                  {evaluationResult.reasons && (
                    <div className="mt-2 text-xs font-mono bg-black/40 px-3 py-1.5 rounded-lg border border-white/10">
                      {evaluationResult.reasons}
                    </div>
                  )}
                </div>
              </div>

              <div className="flex flex-col gap-1.5 font-mono text-xs text-right bg-black/30 p-3 rounded-xl border border-white/10 shrink-0">
                <div>DA: <strong className="text-cyan-300">{evaluationResult.densityAltitudeFt != null ? `${evaluationResult.densityAltitudeFt} FT` : '—'}</strong></div>
                <div>ISA Dev: <strong className="text-slate-200">{evaluationResult.isaDeviationC != null ? `${evaluationResult.isaDeviationC > 0 ? '+' : ''}${evaluationResult.isaDeviationC.toFixed(1)}°C` : '—'}</strong></div>
                <div>Crab Angle: <strong className="text-cyan-400">{evaluationResult.crabAngleDeg != null ? `${evaluationResult.crabAngleDeg}°` : '—'}</strong></div>
              </div>
            </div>
          )}

          {/* Compass & Runway Sufficiency */}
          <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
            <RunwayCompass
              runwayHeading={currentAirport?.runwayHeading || 90}
              runwayLengthFt={currentAirport?.runwayLengthFt || 10000}
              windDirection={evaluationResult.weather?.windDirection}
              windSpeedKt={evaluationResult.weather?.windSpeedKt || 0}
              gustSpeedKt={evaluationResult.weather?.gustSpeedKt}
              maxCrosswindLimitKt={currentAircraft?.maxCrosswindKt || 20}
              crosswindStatus={evaluationResult.crosswindStatus}
              calculatedCrosswindKt={evaluationResult.crosswindKt}
              crabAngleDeg={evaluationResult.crabAngleDeg}
              headwindKt={evaluationResult.headwindKt}
            />

            <RunwaySufficiencyBar
              requiredRunwayLengthFt={currentAircraft?.requiredRunwayLengthFt || 1625}
              availableRunwayLengthFt={currentAirport?.runwayLengthFt || 10000}
              elevationFt={currentAirport?.elevationFt || 1000}
              temperatureC={evaluationResult.weather?.tempC || 20}
              status={evaluationResult.runwaySufficiencyStatus}
              adjustedRunwayRequiredFt={evaluationResult.adjustedRunwayRequiredFt}
              densityAltitudeFt={evaluationResult.densityAltitudeFt}
              isaDeviationC={evaluationResult.isaDeviationC}
              headwindKt={evaluationResult.headwindKt}
            />
          </div>

          {/* Decoded METAR Card */}
          <MetarDecoderCard
            weather={evaluationResult.weather}
            liveDataUsed={evaluationResult.liveDataUsed}
            rawMetar={evaluationResult.weather?.rawMetar}
          />
        </div>
      ) : (
        <div className="bg-[#111a2e] border border-slate-800 rounded-2xl p-12 text-center text-slate-400">
          <Plane className="w-12 h-12 text-slate-600 mx-auto mb-3" />
          <h3 className="text-base font-semibold text-slate-200">No Assessment Loaded</h3>
          <p className="text-xs text-slate-500 mt-1 max-w-sm mx-auto">
            Click "Evaluate Live Risk" above to parse current NOAA METAR feeds and calculate aeronautical safety metrics.
          </p>
        </div>
      )}

      {/* Dispatch Briefing Modal */}
      {isBriefingOpen && evaluationResult && (
        <FlightDispatchBriefing evaluation={evaluationResult} onClose={() => setIsBriefingOpen(false)} />
      )}
    </div>
  );
};
