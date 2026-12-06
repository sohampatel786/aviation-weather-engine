import React, { useState } from 'react';
import { Weight, Users, Fuel, Briefcase, Gauge, AlertTriangle, ShieldCheck, ShieldAlert, ArrowRight } from 'lucide-react';
import { cockpitAudio } from '../utils/cockpitAudio';

/**
 * Aircraft Weight & Balance / Payload Takeoff Distance Calculator
 *
 * Demonstrates how fuel load, passenger count, and cargo increase
 * aircraft weight, extending takeoff ground roll ($TORA$) and landing roll ($LDA$).
 */
export const WeightBalanceCalculator = ({
  aircraft = null,
  availableRunwayFt = 10000,
  densityAltitudeFt = 1500,
  headwindKt = 0,
  className = '',
}) => {
  const [paxCount, setPaxCount] = useState(4);
  const [cargoKg, setCargoKg] = useState(80);
  const [fuelGallons, setFuelGallons] = useState(40);

  const baseRequiredFt = aircraft?.requiredRunwayLengthFt || 1625;
  const maxCrosswind = aircraft?.maxCrosswindKt || 17;

  // Assume aircraft category baseline specs
  const isJet = baseRequiredFt > 4000;
  const avgPaxWeightLbs = 190; // Standard FAA adult + carry-on
  const fuelWeightLbsPerGal = 6.0; // Avgas ~6.0 lbs/gal, Jet-A ~6.7 lbs/gal
  const maxPaxCapacity = isJet ? 180 : 4;
  const maxFuelCapGal = isJet ? 6800 : 56;
  const maxCargoCapacityKg = isJet ? 4500 : 120;

  // Convert inputs to lbs
  const totalPaxLbs = paxCount * avgPaxWeightLbs;
  const totalCargoLbs = cargoKg * 2.20462;
  const totalFuelLbs = fuelGallons * (isJet ? 6.7 : fuelWeightLbsPerGal);
  const totalPayloadLbs = totalPaxLbs + totalCargoLbs;

  // Maximum Takeoff Weight (MTOW estimated from base runway category)
  const estimatedMtowLbs = isJet ? 174200 : 2550;
  const currentTotalWeightLbs = (isJet ? 90000 : 1600) + totalPayloadLbs + totalFuelLbs;

  // Weight penalty calculation: up to +28% runway roll at MTOW
  const weightRatio = Math.min(1.0, (totalPayloadLbs + totalFuelLbs) / (estimatedMtowLbs * 0.45));
  const weightAdjustedFt = baseRequiredFt * (1.0 + weightRatio * 0.28);

  // Density altitude adjustment: +10% per 1,000 ft DA
  const daFactor = Math.max(0, (densityAltitudeFt || 0) / 1000.0) * 0.10;
  const daAdjustedFt = weightAdjustedFt * (1.0 + daFactor);

  // Wind adjustment: -1.1% per kt headwind, +5.0% per kt tailwind
  const windFactor = headwindKt >= 0 ? 1.0 - (headwindKt * 0.011) : 1.0 + (Math.abs(headwindKt) * 0.05);
  const finalRequiredFt = Math.ceil(daAdjustedFt * Math.max(0.6, windFactor));

  const marginFt = availableRunwayFt - finalRequiredFt;
  const marginPercent = Math.round((marginFt / finalRequiredFt) * 100);

  const isSafe = marginFt > 0 && marginPercent >= 10;
  const isCaution = marginFt > 0 && marginPercent < 10;
  const isDangerous = marginFt <= 0;

  return (
    <div className={`bg-[#0e1627] border border-slate-800 rounded-2xl p-5 shadow-2xl ${className}`}>
      {/* Header */}
      <div className="flex flex-col sm:flex-row sm:items-center justify-between pb-4 mb-4 border-b border-slate-800/80 gap-2">
        <div className="flex items-center gap-2.5">
          <div className="p-2 rounded-xl bg-cyan-500/10 border border-cyan-500/30 text-cyan-400">
            <Weight className="w-5 h-5" />
          </div>
          <div>
            <h3 className="font-bold text-slate-100 text-sm tracking-wide uppercase font-sans">
              Payload, Weight & Balance Runway Performance
            </h3>
            <p className="text-[11px] text-slate-400 font-mono">
              Real-time takeoff ground roll adjustment for {aircraft?.name || 'Aircraft'}
            </p>
          </div>
        </div>

        <span
          className={`px-2.5 py-1 rounded-full text-xs font-extrabold border flex items-center gap-1.5 self-start sm:self-auto ${
            isDangerous
              ? 'bg-rose-500/20 text-rose-400 border-rose-500/40'
              : isCaution
              ? 'bg-amber-500/20 text-amber-400 border-amber-500/40'
              : 'bg-emerald-500/20 text-emerald-400 border-emerald-500/40'
          }`}
        >
          {isDangerous ? <ShieldAlert className="w-3.5 h-3.5" /> : isCaution ? <AlertTriangle className="w-3.5 h-3.5" /> : <ShieldCheck className="w-3.5 h-3.5" />}
          {isDangerous ? 'OVERWEIGHT / EXCEEDS RUNWAY' : isCaution ? 'MARGINAL BUFFER' : 'WEIGHT WITHIN LIMITS'}
        </span>
      </div>

      {/* Sliders Grid */}
      <div className="grid grid-cols-1 md:grid-cols-3 gap-4 mb-5">
        {/* Passengers Slider */}
        <div className="bg-slate-950/80 border border-slate-800 rounded-xl p-3.5 space-y-2">
          <div className="flex items-center justify-between text-xs font-mono">
            <span className="text-slate-400 flex items-center gap-1.5">
              <Users className="w-3.5 h-3.5 text-cyan-400" /> Passenger Load
            </span>
            <strong className="text-cyan-300 font-bold">{paxCount} POB ({Math.round(totalPaxLbs)} lbs)</strong>
          </div>
          <input
            type="range"
            min="1"
            max={maxPaxCapacity}
            value={paxCount}
            onChange={(e) => {
              setPaxCount(Number(e.target.value));
              cockpitAudio.playBeep(600, 0.02);
            }}
            className="w-full accent-cyan-400 cursor-pointer"
          />
          <div className="flex justify-between text-[10px] text-slate-500 font-mono">
            <span>1 Pilot</span>
            <span>Max: {maxPaxCapacity} Seats</span>
          </div>
        </div>

        {/* Cargo Slider */}
        <div className="bg-slate-950/80 border border-slate-800 rounded-xl p-3.5 space-y-2">
          <div className="flex items-center justify-between text-xs font-mono">
            <span className="text-slate-400 flex items-center gap-1.5">
              <Briefcase className="w-3.5 h-3.5 text-amber-400" /> Cargo & Baggage
            </span>
            <strong className="text-amber-300 font-bold">{cargoKg} kg ({Math.round(totalCargoLbs)} lbs)</strong>
          </div>
          <input
            type="range"
            min="0"
            max={maxCargoCapacityKg}
            step="5"
            value={cargoKg}
            onChange={(e) => {
              setCargoKg(Number(e.target.value));
              cockpitAudio.playBeep(650, 0.02);
            }}
            className="w-full accent-amber-400 cursor-pointer"
          />
          <div className="flex justify-between text-[10px] text-slate-500 font-mono">
            <span>0 kg</span>
            <span>Max: {maxCargoCapacityKg} kg</span>
          </div>
        </div>

        {/* Fuel Slider */}
        <div className="bg-slate-950/80 border border-slate-800 rounded-xl p-3.5 space-y-2">
          <div className="flex items-center justify-between text-xs font-mono">
            <span className="text-slate-400 flex items-center gap-1.5">
              <Fuel className="w-3.5 h-3.5 text-emerald-400" /> Fuel on Board
            </span>
            <strong className="text-emerald-300 font-bold">{fuelGallons} Gal ({Math.round(totalFuelLbs)} lbs)</strong>
          </div>
          <input
            type="range"
            min="5"
            max={maxFuelCapGal}
            step={isJet ? 50 : 2}
            value={fuelGallons}
            onChange={(e) => {
              setFuelGallons(Number(e.target.value));
              cockpitAudio.playBeep(700, 0.02);
            }}
            className="w-full accent-emerald-400 cursor-pointer"
          />
          <div className="flex justify-between text-[10px] text-slate-500 font-mono">
            <span>Min (5 Gal)</span>
            <span>Tanks Full ({maxFuelCapGal} Gal)</span>
          </div>
        </div>
      </div>

      {/* Dynamic Results Banner */}
      <div className="grid grid-cols-2 sm:grid-cols-4 gap-3 text-xs font-mono mb-4">
        <div className="bg-slate-950/80 border border-slate-800 p-3 rounded-xl shadow-inner">
          <div className="text-[10px] text-slate-400 uppercase">Gross Takeoff Weight</div>
          <div className="text-base font-bold text-slate-100 mt-1">{Math.round(currentTotalWeightLbs).toLocaleString()} lbs</div>
          <div className="text-[10px] text-slate-500">Payload: {Math.round(totalPayloadLbs)} lbs</div>
        </div>

        <div className="bg-slate-950/80 border border-slate-800 p-3 rounded-xl shadow-inner">
          <div className="text-[10px] text-slate-400 uppercase">Base Empty Req</div>
          <div className="text-base font-bold text-slate-300 mt-1">{baseRequiredFt.toLocaleString()} FT</div>
          <div className="text-[10px] text-slate-500">Sea Level, Std Temp</div>
        </div>

        <div className="bg-slate-950/80 border border-slate-800 p-3 rounded-xl shadow-inner">
          <div className="text-[10px] text-slate-400 uppercase">Weight + DA Required</div>
          <div className={`text-base font-bold mt-1 ${isDangerous ? 'text-rose-400' : 'text-amber-400'}`}>
            {finalRequiredFt.toLocaleString()} FT
          </div>
          <div className="text-[10px] text-amber-500">+{Math.round(finalRequiredFt - baseRequiredFt)} FT penalty</div>
        </div>

        <div className={`border p-3 rounded-xl shadow-inner ${isDangerous ? 'bg-rose-950/30 border-rose-500/40' : 'bg-emerald-950/30 border-emerald-500/40'}`}>
          <div className="text-[10px] text-slate-400 uppercase">Runway Margin Buffer</div>
          <div className={`text-base font-bold mt-1 ${marginFt > 0 ? 'text-emerald-400' : 'text-rose-400'}`}>
            {marginFt > 0 ? `+${marginFt.toLocaleString()} FT` : `${marginFt.toLocaleString()} FT`}
          </div>
          <div className="text-[10px] opacity-80">{marginPercent > 0 ? `+${marginPercent}% Margin` : 'Deficit!'}</div>
        </div>
      </div>
    </div>
  );
};
