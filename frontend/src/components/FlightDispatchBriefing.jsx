import React from 'react';
import { FileText, Printer, X, Gauge, Thermometer, ArrowUp, Navigation, Download } from 'lucide-react';
import { generateFlightReleasePdf } from '../utils/pdfGenerator';
import { cockpitAudio } from '../utils/cockpitAudio';

/**
 * Printable & Downloadable Official Flight Dispatch Briefing Release Modal
 */
export const FlightDispatchBriefing = ({ evaluation, onClose }) => {
  if (!evaluation) return null;

  const isDangerous =
    evaluation.crosswindStatus === 'DANGEROUS' ||
    evaluation.runwaySufficiencyStatus === 'DANGEROUS' ||
    evaluation.runwaySufficiencyStatus === 'INSUFFICIENT';
  const isCaution =
    (evaluation.crosswindStatus === 'CAUTION' ||
      evaluation.crosswindStatus === 'UNCERTAIN' ||
      evaluation.runwaySufficiencyStatus === 'CAUTION' ||
      evaluation.runwaySufficiencyStatus === 'MARGINAL') &&
    !isDangerous;

  const decision = isDangerous ? 'NO-GO' : isCaution ? 'CAUTION ADVISED' : 'GO - RELEASED';
  const decisionStyle = isDangerous
    ? 'border-rose-500 text-rose-400 bg-rose-500/10'
    : isCaution
    ? 'border-amber-500 text-amber-400 bg-amber-500/10'
    : 'border-emerald-500 text-emerald-400 bg-emerald-500/10';

  const handleDownloadPdf = () => {
    cockpitAudio.playSuccessChime();
    generateFlightReleasePdf(evaluation);
  };

  return (
    <div className="fixed inset-0 z-50 bg-black/80 backdrop-blur-md flex items-center justify-center p-4 overflow-y-auto">
      <div className="bg-[#0f172a] border border-slate-700 rounded-3xl max-w-3xl w-full p-6 sm:p-8 shadow-2xl space-y-6 print:bg-white print:border-none print:shadow-none">
        {/* Header with Print, PDF Download, and Close */}
        <div className="flex items-center justify-between pb-4 border-b border-slate-800 print:hidden">
          <div className="flex items-center gap-2 text-cyan-400">
            <FileText className="w-5 h-5" />
            <h2 className="text-base font-bold uppercase tracking-wider text-slate-100 font-sans">
              Official Flight Dispatch Briefing
            </h2>
          </div>
          <div className="flex items-center gap-2">
            <button
              onClick={handleDownloadPdf}
              className="px-3.5 py-1.5 bg-gradient-to-r from-cyan-500 to-blue-600 hover:from-cyan-400 hover:to-blue-500 text-slate-950 rounded-xl text-xs font-bold flex items-center gap-1.5 shadow-md cursor-pointer transition-all active:scale-98"
            >
              <Download className="w-4 h-4" /> Download PDF Release
            </button>
            <button
              onClick={() => window.print()}
              className="px-3 py-1.5 bg-slate-800 hover:bg-slate-700 text-slate-100 rounded-xl text-xs font-semibold flex items-center gap-1.5 cursor-pointer"
            >
              <Printer className="w-4 h-4" /> Print
            </button>
            <button
              onClick={onClose}
              className="p-1.5 text-slate-400 hover:text-white rounded-lg cursor-pointer transition-colors"
            >
              <X className="w-5 h-5" />
            </button>
          </div>
        </div>

        {/* Document Body */}
        <div className="space-y-6 font-sans">
          {/* Title */}
          <div className="text-center pb-4 border-b-2 border-slate-800">
            <h1 className="text-lg font-black uppercase tracking-tight text-slate-100 m-0 p-0">
              Aeronautical Weather & Risk Dispatch Briefing
            </h1>
            <p className="text-xs font-mono text-slate-400 mt-1">
              Doc ID: REL-{evaluation.id || 'LIVE'} | UTC: {new Date().toISOString().replace('T', ' ').substring(0, 19)}Z
            </p>
          </div>

          {/* Status Stamp */}
          <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-4 bg-slate-900/90 border border-slate-800 p-4 rounded-2xl">
            <div>
              <span className="text-[11px] font-mono text-slate-400 uppercase block">Operational Dispatch Release</span>
              <div className="text-sm font-bold text-slate-100 mt-0.5">
                {evaluation.icaoCode} — {evaluation.airportName || 'Destination'}
              </div>
              <div className="text-xs text-slate-300 mt-0.5">
                Aircraft: <strong className="text-white">{evaluation.aircraftName}</strong>
              </div>
            </div>
            <div className={`px-4 py-2 border-2 rounded-xl text-center font-black tracking-widest text-sm uppercase ${decisionStyle}`}>
              {decision}
            </div>
          </div>

          {/* Raw METAR */}
          {evaluation.weather?.rawMetar && (
            <div className="space-y-1">
              <span className="text-[11px] font-semibold text-slate-400 uppercase tracking-wider">
                Surface Observation (METAR)
              </span>
              <div className="bg-slate-950 border border-slate-800 p-3 rounded-xl font-mono text-xs text-cyan-300 overflow-x-auto">
                {evaluation.weather.rawMetar}
              </div>
            </div>
          )}

          {/* Physics Matrix */}
          <div className="space-y-2">
            <span className="text-[11px] font-semibold text-slate-400 uppercase tracking-wider">
              Aeronautical Physics Assessment
            </span>
            <div className="grid grid-cols-2 sm:grid-cols-4 gap-3 text-xs">
              {[
                { label: 'Pressure Altitude', value: evaluation.pressureAltitudeFt != null ? `${evaluation.pressureAltitudeFt} FT` : 'N/A', icon: <Gauge className="w-3.5 h-3.5 text-cyan-400" /> },
                { label: 'Density Altitude', value: evaluation.densityAltitudeFt != null ? `${evaluation.densityAltitudeFt} FT` : 'N/A', icon: <ArrowUp className="w-3.5 h-3.5 text-amber-400" />, high: evaluation.densityAltitudeFt > 3000 },
                { label: 'ISA Deviation', value: evaluation.isaDeviationC != null ? `${evaluation.isaDeviationC > 0 ? '+' : ''}${evaluation.isaDeviationC.toFixed(1)}°C` : 'N/A', icon: <Thermometer className="w-3.5 h-3.5 text-cyan-400" /> },
                { label: 'Crab Angle', value: evaluation.crabAngleDeg != null ? `${evaluation.crabAngleDeg}°` : 'N/A', icon: <Navigation className="w-3.5 h-3.5 text-cyan-400" /> },
              ].map((item, idx) => (
                <div key={idx} className="bg-slate-900/80 border border-slate-800 p-3 rounded-xl">
                  <div className="text-slate-400 uppercase text-[10px] flex items-center gap-1">{item.icon} {item.label}</div>
                  <div className={`font-mono font-bold text-sm mt-1 ${item.high ? 'text-amber-400' : 'text-slate-100'}`}>{item.value}</div>
                </div>
              ))}
            </div>
          </div>

          {/* Wind & Runway Vectors */}
          <div className="grid grid-cols-1 sm:grid-cols-2 gap-4 text-xs">
            <div className="bg-slate-900/80 border border-slate-800 p-4 rounded-2xl space-y-2">
              <div className="flex items-center justify-between border-b border-slate-800 pb-2">
                <span className="font-bold uppercase text-slate-300">Crosswind Analysis</span>
                <span className="font-mono text-cyan-400">{evaluation.crosswindStatus}</span>
              </div>
              <div className="flex justify-between py-1 border-b border-slate-800/60">
                <span className="text-slate-400">Crosswind:</span>
                <span className="font-mono font-bold">{evaluation.crosswindKt} KT</span>
              </div>
              <div className="flex justify-between py-1 border-b border-slate-800/60">
                <span className="text-slate-400">Headwind/Tailwind:</span>
                <span className="font-mono font-bold">
                  {evaluation.headwindKt != null ? (evaluation.headwindKt >= 0 ? `+${evaluation.headwindKt} KT (Head)` : `${evaluation.headwindKt} KT (Tail)`) : 'N/A'}
                </span>
              </div>
            </div>

            <div className="bg-slate-900/80 border border-slate-800 p-4 rounded-2xl space-y-2">
              <div className="flex items-center justify-between border-b border-slate-800 pb-2">
                <span className="font-bold uppercase text-slate-300">Runway Sufficiency</span>
                <span className="font-mono text-cyan-400">{evaluation.runwaySufficiencyStatus}</span>
              </div>
              <div className="flex justify-between py-1 border-b border-slate-800/60">
                <span className="text-slate-400">Adjusted Required:</span>
                <span className="font-mono font-bold text-cyan-400">
                  {evaluation.adjustedRunwayRequiredFt ? Math.round(evaluation.adjustedRunwayRequiredFt) + ' FT' : 'N/A'}
                </span>
              </div>
              <div className="flex justify-between py-1 border-b border-slate-800/60">
                <span className="text-slate-400">Data Source:</span>
                <span className="font-mono">{evaluation.liveDataUsed ? 'Live NOAA API' : 'Database Cache'}</span>
              </div>
            </div>
          </div>

          {/* Rationale */}
          {evaluation.reasons && (
            <div className="bg-slate-950/80 border border-slate-800 p-3.5 rounded-xl text-xs space-y-1">
              <span className="font-semibold text-slate-300 uppercase text-[10px] tracking-wider block">
                Evaluation Rationale
              </span>
              <p className="font-mono text-slate-300 text-[11px] leading-relaxed">{evaluation.reasons}</p>
            </div>
          )}

          {/* Sign-off */}
          <div className="pt-4 border-t-2 border-slate-800 grid grid-cols-2 gap-8 text-xs">
            <div className="space-y-8">
              <span className="text-slate-400 font-semibold block">Flight Dispatcher Signature:</span>
              <div className="border-b border-slate-600 pt-4" />
            </div>
            <div className="space-y-8">
              <span className="text-slate-400 font-semibold block">Pilot-in-Command Acceptance:</span>
              <div className="border-b border-slate-600 pt-4" />
            </div>
          </div>
        </div>
      </div>
    </div>
  );
};
