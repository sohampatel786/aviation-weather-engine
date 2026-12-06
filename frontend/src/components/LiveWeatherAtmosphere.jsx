import React, { useEffect, useRef, useState } from 'react';
import { Cloud, CloudLightning, CloudRain, CloudSnow, Sun, Wind, Eye, Sparkles, Volume2, VolumeX } from 'lucide-react';
import { cockpitAudio } from '../utils/cockpitAudio';

/**
 * Atmospheric Sky & Wind Particle Canvas Visualizer
 *
 * Dynamically renders live meteorological conditions:
 * - Wind stream particles flowing in the exact wind heading (0-360°) and speed
 * - Thunderstorm with procedural branching lightning bolts & storm glow
 * - Rain streaks angled by the wind vector
 * - Snow flakes drifting aerodynamically
 * - Fog / Low visibility mist layers
 * - Clear skies with high-altitude solar rays
 */
export const LiveWeatherAtmosphere = ({
  weather = null,
  liveDataUsed = false,
  airportName = '',
  icaoCode = '',
  onSimulateWeather = null,
}) => {
  const canvasRef = useRef(null);
  const [audioEnabled, setAudioEnabled] = useState(!cockpitAudio.isMuted());
  const [weatherOverride, setWeatherOverride] = useState(null); // null = use live METAR, else 'TS' | 'RA' | 'SN' | 'FG' | 'CLR'

  // Extract or simulate weather variables
  const windDir = weather?.windDirection === 'VRB' ? 45 : parseFloat(weather?.windDirection) || 90;
  const windSpeed = parseFloat(weather?.windSpeedKt) || 12;
  const gustSpeed = parseFloat(weather?.gustSpeedKt) || 0;
  const visibility = parseFloat(weather?.visibilitySm) || 10;
  const temp = weather?.tempC ?? 20;

  // Detect condition from METAR text or cloud layers
  const detectWeatherType = () => {
    if (weatherOverride) return weatherOverride;
    if (!weather) return 'CLR';

    const raw = (weather.rawMetar || '').toUpperCase();
    const clouds = weather.cloudLayers || [];

    const hasTS = raw.includes('TS') || raw.includes('CB') || raw.includes('SQ') || clouds.some(c => c.modifier === 'CB');
    if (hasTS) return 'TS';

    const hasSN = raw.includes('SN') || raw.includes('BLSN') || (temp <= 0 && raw.includes('DZ'));
    if (hasSN) return 'SN';

    const hasRA = raw.includes('RA') || raw.includes('DZ') || raw.includes('SHRA');
    if (hasRA) return 'RA';

    const hasFG = raw.includes('FG') || raw.includes('BR') || raw.includes('HZ') || visibility <= 2.0;
    if (hasFG) return 'FG';

    const isCloudy = clouds.some(c => ['BKN', 'OVC'].includes(c.cover));
    if (isCloudy) return 'OVC';

    return 'CLR';
  };

  const activeWeatherType = detectWeatherType();

  // Handle audio toggle
  const toggleAudio = () => {
    const isUnmuted = cockpitAudio.toggleMute();
    setAudioEnabled(isUnmuted);
  };

  useEffect(() => {
    const canvas = canvasRef.current;
    if (!canvas) return;
    const ctx = canvas.getContext('2d');
    let animationFrameId;

    // Resize canvas to match display size
    const resizeCanvas = () => {
      const rect = canvas.getBoundingClientRect();
      canvas.width = rect.width * window.devicePixelRatio;
      canvas.height = rect.height * window.devicePixelRatio;
      ctx.scale(window.devicePixelRatio, window.devicePixelRatio);
    };
    resizeCanvas();
    window.addEventListener('resize', resizeCanvas);

    const width = () => canvas.getBoundingClientRect().width;
    const height = () => canvas.getBoundingClientRect().height;

    // Convert meteorological wind direction (where wind comes FROM) to particle flow vector (where wind goes TO)
    // In aviation: 090° means wind from East towards West (angle 270° in Cartesian)
    const flowAngleRad = ((windDir + 180) % 360) * (Math.PI / 180);
    const speedFactor = Math.max(0.8, Math.min(6, windSpeed * 0.12));
    const vx = Math.cos(flowAngleRad) * speedFactor;
    const vy = Math.sin(flowAngleRad) * speedFactor;

    // 1. Wind Particles
    const windParticleCount = Math.min(100, Math.max(35, Math.round(windSpeed * 2.5)));
    const windParticles = Array.from({ length: windParticleCount }, () => ({
      x: Math.random() * (width() + 100) - 50,
      y: Math.random() * (height() + 100) - 50,
      len: 10 + Math.random() * 25 + windSpeed * 0.8,
      speed: 0.6 + Math.random() * 0.8,
      opacity: 0.15 + Math.random() * 0.45,
      width: 1 + Math.random() * 1.5,
      hue: windSpeed > 25 ? '0, 212, 255' : '148, 163, 184',
    }));

    // 2. Rain Streaks (for RA and TS)
    const rainCount = activeWeatherType === 'TS' ? 140 : activeWeatherType === 'RA' ? 90 : 0;
    const rainDrops = Array.from({ length: rainCount }, () => ({
      x: Math.random() * (width() + 200) - 100,
      y: Math.random() * height(),
      len: 14 + Math.random() * 20,
      speedY: 10 + Math.random() * 8,
      speedX: vx * 1.5,
      opacity: 0.3 + Math.random() * 0.5,
    }));

    // 3. Snowflakes (for SN)
    const snowCount = activeWeatherType === 'SN' ? 80 : 0;
    const snowFlakes = Array.from({ length: snowCount }, () => ({
      x: Math.random() * (width() + 100) - 50,
      y: Math.random() * height(),
      r: 1.5 + Math.random() * 2.5,
      wobble: Math.random() * Math.PI * 2,
      wobbleSpeed: 0.02 + Math.random() * 0.04,
      speedY: 0.8 + Math.random() * 1.2,
      speedX: vx * 0.5,
      opacity: 0.4 + Math.random() * 0.5,
    }));

    // 4. Lightning System (for TS)
    let lightningTimer = 0;
    let lightningFlash = 0;
    let lightningBolts = [];

    const createLightning = () => {
      const startX = width() * (0.2 + Math.random() * 0.6);
      const startY = 0;
      const bolt = [{ x: startX, y: startY }];
      let curX = startX;
      let curY = startY;

      while (curY < height() * 0.85) {
        curX += (Math.random() - 0.5) * 45;
        curY += 15 + Math.random() * 25;
        bolt.push({ x: curX, y: curY });
      }
      return bolt;
    };

    // Main render loop
    let tick = 0;
    const render = () => {
      tick++;
      const w = width();
      const h = height();

      ctx.clearRect(0, 0, w, h);

      // --- Background Atmosphere Gradient ---
      const bgGrad = ctx.createLinearGradient(0, 0, 0, h);
      if (activeWeatherType === 'TS') {
        bgGrad.addColorStop(0, '#090918');
        bgGrad.addColorStop(0.5, '#0f1227');
        bgGrad.addColorStop(1, '#090d1a');
      } else if (activeWeatherType === 'RA') {
        bgGrad.addColorStop(0, '#0a101f');
        bgGrad.addColorStop(1, '#0d172a');
      } else if (activeWeatherType === 'SN') {
        bgGrad.addColorStop(0, '#0d1527');
        bgGrad.addColorStop(1, '#131e38');
      } else if (activeWeatherType === 'FG') {
        bgGrad.addColorStop(0, '#101a2c');
        bgGrad.addColorStop(0.6, '#18243b');
        bgGrad.addColorStop(1, '#0e1626');
      } else {
        // Clear / VFR Azure Cockpit Sky
        bgGrad.addColorStop(0, '#081022');
        bgGrad.addColorStop(0.4, '#0c1730');
        bgGrad.addColorStop(1, '#091224');
      }
      ctx.fillStyle = bgGrad;
      ctx.fillRect(0, 0, w, h);

      // --- Subtle Tactical Grid Overlay ---
      ctx.strokeStyle = 'rgba(30, 45, 74, 0.25)';
      ctx.lineWidth = 1;
      const gridSize = 40;
      for (let gx = 0; gx < w; gx += gridSize) {
        ctx.beginPath();
        ctx.moveTo(gx, 0);
        ctx.lineTo(gx, h);
        ctx.stroke();
      }
      for (let gy = 0; gy < h; gy += gridSize) {
        ctx.beginPath();
        ctx.moveTo(0, gy);
        ctx.lineTo(w, gy);
        ctx.stroke();
      }

      // --- Thunderstorm Lightning Flashes ---
      if (activeWeatherType === 'TS') {
        lightningTimer++;
        if (lightningTimer > 160 && Math.random() < 0.03) {
          lightningTimer = 0;
          lightningFlash = 0.8;
          lightningBolts = [createLightning()];
          if (Math.random() < 0.5) {
            setTimeout(() => { lightningBolts.push(createLightning()); lightningFlash = 0.6; }, 60);
          }
          if (audioEnabled) cockpitAudio.playBeep(120, 0.4, 'sawtooth', 0.1);
        }

        if (lightningFlash > 0) {
          ctx.fillStyle = `rgba(180, 200, 255, ${lightningFlash * 0.35})`;
          ctx.fillRect(0, 0, w, h);
          lightningFlash -= 0.04;

          // Draw lightning bolts
          ctx.strokeStyle = `rgba(220, 235, 255, ${Math.min(1, lightningFlash + 0.4)})`;
          ctx.lineWidth = 2.5;
          ctx.shadowColor = '#00d4ff';
          ctx.shadowBlur = 15;

          lightningBolts.forEach(bolt => {
            if (bolt.length < 2) return;
            ctx.beginPath();
            ctx.moveTo(bolt[0].x, bolt[0].y);
            for (let i = 1; i < bolt.length; i++) {
              ctx.lineTo(bolt[i].x, bolt[i].y);
            }
            ctx.stroke();
          });
          ctx.shadowBlur = 0;
        }
      }

      // --- Fog / Volumetric Mist Waves ---
      if (activeWeatherType === 'FG') {
        const mistCount = 3;
        for (let m = 0; m < mistCount; m++) {
          const shift = Math.sin((tick * 0.008) + (m * 2)) * 40;
          const yPos = (h * 0.3) + (m * (h * 0.25));
          const mistGrad = ctx.createRadialGradient(w * 0.5 + shift, yPos, 20, w * 0.5 + shift, yPos, w * 0.7);
          mistGrad.addColorStop(0, 'rgba(148, 163, 184, 0.22)');
          mistGrad.addColorStop(0.5, 'rgba(100, 116, 139, 0.12)');
          mistGrad.addColorStop(1, 'rgba(15, 23, 42, 0)');

          ctx.fillStyle = mistGrad;
          ctx.fillRect(0, 0, w, h);
        }
      }

      // --- Clear Sky Horizon Solar Glow ---
      if (activeWeatherType === 'CLR') {
        const sunX = w * 0.85;
        const sunY = h * 0.2;
        const sunGrad = ctx.createRadialGradient(sunX, sunY, 5, sunX, sunY, 180);
        sunGrad.addColorStop(0, 'rgba(0, 212, 255, 0.2)');
        sunGrad.addColorStop(0.3, 'rgba(0, 255, 136, 0.08)');
        sunGrad.addColorStop(1, 'rgba(11, 18, 32, 0)');
        ctx.fillStyle = sunGrad;
        ctx.beginPath();
        ctx.arc(sunX, sunY, 180, 0, Math.PI * 2);
        ctx.fill();
      }

      // --- Render Rain Streaks ---
      if (rainDrops.length > 0) {
        ctx.lineWidth = 1.2;
        for (const drop of rainDrops) {
          drop.x += drop.speedX;
          drop.y += drop.speedY;

          if (drop.y > h) {
            drop.y = -20;
            drop.x = Math.random() * (w + 200) - 100;
          }
          if (drop.x > w + 100) drop.x = -50;
          if (drop.x < -100) drop.x = w + 50;

          const angle = Math.atan2(drop.speedY, drop.speedX);
          const endX = drop.x - Math.cos(angle) * drop.len;
          const endY = drop.y - Math.sin(angle) * drop.len;

          ctx.strokeStyle = `rgba(148, 197, 255, ${drop.opacity})`;
          ctx.beginPath();
          ctx.moveTo(drop.x, drop.y);
          ctx.lineTo(endX, endY);
          ctx.stroke();
        }
      }

      // --- Render Snow Flakes ---
      if (snowFlakes.length > 0) {
        for (const flake of snowFlakes) {
          flake.wobble += flake.wobbleSpeed;
          flake.x += flake.speedX + Math.sin(flake.wobble) * 0.8;
          flake.y += flake.speedY;

          if (flake.y > h) {
            flake.y = -10;
            flake.x = Math.random() * (w + 100) - 50;
          }
          if (flake.x > w + 100) flake.x = -50;
          if (flake.x < -100) flake.x = w + 50;

          ctx.fillStyle = `rgba(240, 246, 255, ${flake.opacity})`;
          ctx.beginPath();
          ctx.arc(flake.x, flake.y, flake.r, 0, Math.PI * 2);
          ctx.fill();
        }
      }

      // --- Render Wind Stream Particles ---
      for (const p of windParticles) {
        p.x += vx * p.speed;
        p.y += vy * p.speed;

        // Wrap around boundaries smoothly
        if (p.x > w + 80) p.x = -50;
        if (p.x < -80) p.x = w + 50;
        if (p.y > h + 80) p.y = -50;
        if (p.y < -80) p.y = h + 50;

        const tailX = p.x - (vx * p.speed * 4);
        const tailY = p.y - (vy * p.speed * 4);

        const grad = ctx.createLinearGradient(tailX, tailY, p.x, p.y);
        grad.addColorStop(0, `rgba(${p.hue}, 0)`);
        grad.addColorStop(1, `rgba(${p.hue}, ${p.opacity})`);

        ctx.strokeStyle = grad;
        ctx.lineWidth = p.width;
        ctx.lineCap = 'round';
        ctx.beginPath();
        ctx.moveTo(tailX, tailY);
        ctx.lineTo(p.x, p.y);
        ctx.stroke();

        // Glowing particle head for higher wind speeds
        if (windSpeed > 15) {
          ctx.fillStyle = `rgba(${p.hue}, ${p.opacity * 1.3})`;
          ctx.beginPath();
          ctx.arc(p.x, p.y, p.width * 0.8, 0, Math.PI * 2);
          ctx.fill();
        }
      }

      animationFrameId = requestAnimationFrame(render);
    };

    render();

    return () => {
      window.removeEventListener('resize', resizeCanvas);
      cancelAnimationFrame(animationFrameId);
    };
  }, [windDir, windSpeed, gustSpeed, activeWeatherType, audioEnabled]);

  // Weather presets for quick interactive exploration
  const PRESETS = [
    { id: 'CLR', label: 'Clear VFR', icon: Sun, color: 'text-emerald-400', border: 'hover:border-emerald-500/50' },
    { id: 'TS', label: 'Thunderstorm (CB)', icon: CloudLightning, color: 'text-purple-400', border: 'hover:border-purple-500/50' },
    { id: 'RA', label: 'Heavy Rain', icon: CloudRain, color: 'text-cyan-400', border: 'hover:border-cyan-500/50' },
    { id: 'SN', label: 'Snow Blizzard', icon: CloudSnow, color: 'text-indigo-300', border: 'hover:border-indigo-400/50' },
    { id: 'FG', label: 'Dense Fog (IFR)', icon: Eye, color: 'text-amber-400', border: 'hover:border-amber-500/50' },
  ];

  return (
    <div className="relative rounded-2xl overflow-hidden border border-slate-800/80 shadow-2xl bg-[#090e1a] mb-6">
      {/* Background Interactive Particle Canvas */}
      <canvas
        ref={canvasRef}
        className="absolute inset-0 w-full h-full pointer-events-none z-0"
      />

      {/* Atmospheric Vignette & Cockpit Glass Sheen */}
      <div className="absolute inset-0 bg-gradient-to-t from-[#090d17] via-transparent to-transparent pointer-events-none z-0 opacity-85" />
      <div className="absolute inset-0 bg-[radial-gradient(ellipse_at_center,transparent_40%,rgba(6,10,20,0.7)_100%)] pointer-events-none z-0" />

      {/* Foreground Content Container */}
      <div className="relative z-10 p-5 md:p-6 backdrop-blur-[1px]">
        {/* Top Header Bar */}
        <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-4 pb-4 border-b border-slate-800/60">
          <div className="flex items-center gap-3">
            <div className="w-10 h-10 rounded-xl bg-slate-900/90 border border-slate-700/80 flex items-center justify-center shadow-inner">
              {activeWeatherType === 'TS' ? <CloudLightning className="w-5 h-5 text-purple-400 animate-pulse" /> :
               activeWeatherType === 'RA' ? <CloudRain className="w-5 h-5 text-cyan-400" /> :
               activeWeatherType === 'SN' ? <CloudSnow className="w-5 h-5 text-indigo-300" /> :
               activeWeatherType === 'FG' ? <Eye className="w-5 h-5 text-amber-400" /> :
               <Sun className="w-5 h-5 text-emerald-400" />}
            </div>
            <div>
              <div className="flex items-center gap-2">
                <h2 className="text-base sm:text-lg font-bold text-slate-100 tracking-wide font-sans">
                  {icaoCode ? `${icaoCode} Atmosphere & Dynamic Wind Stream Engine` : 'Atmospheric Sky & Wind Stream Engine'}
                </h2>
                <span className="text-[10px] font-mono px-2 py-0.5 rounded-full bg-cyan-950/60 text-cyan-400 border border-cyan-500/40 font-bold">
                  {liveDataUsed && !weatherOverride ? 'LIVE METAR FEED' : 'SIMULATION MODE'}
                </span>
              </div>
              <p className="text-xs text-slate-400">
                Live wind vector particle physics streaming in exact magnetic heading ({String(Math.round(windDir)).padStart(3, '0')}°) at {windSpeed} KT.
              </p>
            </div>
          </div>

          {/* Audio & Live Reset Controls */}
          <div className="flex items-center gap-2">
            <button
              onClick={toggleAudio}
              className={`p-2.5 rounded-xl border text-xs font-semibold flex items-center gap-1.5 transition-all cursor-pointer ${
                audioEnabled
                  ? 'bg-cyan-950/60 text-cyan-300 border-cyan-500/50 shadow-md shadow-cyan-500/20'
                  : 'bg-slate-900/80 text-slate-400 border-slate-800 hover:text-slate-200'
              }`}
              title={audioEnabled ? 'Avionics audio enabled' : 'Avionics audio muted'}
            >
              {audioEnabled ? <Volume2 className="w-4 h-4 text-cyan-400" /> : <VolumeX className="w-4 h-4" />}
              <span className="hidden md:inline">{audioEnabled ? 'Cockpit Audio ON' : 'Audio Muted'}</span>
            </button>

            {weatherOverride && (
              <button
                onClick={() => setWeatherOverride(null)}
                className="px-3 py-2 rounded-xl bg-slate-800 hover:bg-slate-700 text-xs text-slate-200 border border-slate-700 font-medium transition-all cursor-pointer"
              >
                Reset to Live
              </button>
            )}
          </div>
        </div>

        {/* Tactical Telemetry Ribbon */}
        <div className="grid grid-cols-2 sm:grid-cols-4 gap-3 my-4">
          {/* Surface Wind Stream */}
          <div className="bg-slate-950/70 border border-slate-800/80 rounded-xl p-3 backdrop-blur-md">
            <div className="text-[10px] font-semibold text-slate-400 uppercase tracking-wider mb-1 flex items-center gap-1.5">
              <Wind className="w-3.5 h-3.5 text-cyan-400 animate-pulse" /> Wind Direction & Speed
            </div>
            <div className="flex items-baseline gap-2">
              <span className="font-mono text-lg font-bold text-slate-100">
                {String(Math.round(windDir)).padStart(3, '0')}°
              </span>
              <span className="font-mono text-sm text-cyan-400 font-bold">
                @ {windSpeed} KT
              </span>
              {gustSpeed > 0 && (
                <span className="text-[10px] font-mono font-bold text-amber-400 bg-amber-950/60 px-1.5 py-0.5 rounded border border-amber-500/30">
                  G{gustSpeed}
                </span>
              )}
            </div>
          </div>

          {/* Active Flight Atmosphere */}
          <div className="bg-slate-950/70 border border-slate-800/80 rounded-xl p-3 backdrop-blur-md">
            <div className="text-[10px] font-semibold text-slate-400 uppercase tracking-wider mb-1 flex items-center gap-1.5">
              <Cloud className="w-3.5 h-3.5 text-slate-400" /> Sky Condition
            </div>
            <div className="font-mono text-base font-bold text-slate-100">
              {activeWeatherType === 'TS' ? '⚡ Thunderstorm (CB)' :
               activeWeatherType === 'RA' ? '🌧️ Rain Showers' :
               activeWeatherType === 'SN' ? '❄️ Snow / Freezing' :
               activeWeatherType === 'FG' ? '🌫️ Fog / Low Ceiling' :
               '☀️ Clear / VFR Skies'}
            </div>
          </div>

          {/* Visibility Range */}
          <div className="bg-slate-950/70 border border-slate-800/80 rounded-xl p-3 backdrop-blur-md">
            <div className="text-[10px] font-semibold text-slate-400 uppercase tracking-wider mb-1 flex items-center gap-1.5">
              <Eye className="w-3.5 h-3.5 text-emerald-400" /> Surface Visibility
            </div>
            <div className="font-mono text-base font-bold text-slate-100">
              {visibility >= 10 ? '10+ Statute Miles' : `${visibility} SM`}
            </div>
          </div>

          {/* Air Temperature */}
          <div className="bg-slate-950/70 border border-slate-800/80 rounded-xl p-3 backdrop-blur-md">
            <div className="text-[10px] font-semibold text-slate-400 uppercase tracking-wider mb-1 flex items-center gap-1.5">
              <Sparkles className="w-3.5 h-3.5 text-cyan-400" /> Ambient Temp
            </div>
            <div className="font-mono text-base font-bold text-slate-100">
              {temp >= 0 ? `+${temp}°C` : `${temp}°C`} ({Math.round(temp * 9/5 + 32)}°F)
            </div>
          </div>
        </div>

        {/* Quick Weather Preset Condition Simulator (Inspired by HorizonX & Motion.dev) */}
        <div className="pt-2">
          <div className="text-[11px] font-semibold text-slate-400 uppercase tracking-wider mb-2 flex items-center gap-1.5">
            <span>Simulate Atmosphere Types & Extreme Weather:</span>
          </div>
          <div className="flex flex-wrap gap-2">
            {PRESETS.map((p) => {
              const Icon = p.icon;
              const isSelected = activeWeatherType === p.id && weatherOverride === p.id;
              return (
                <button
                  key={p.id}
                  onClick={() => {
                    setWeatherOverride(p.id);
                    if (audioEnabled) cockpitAudio.playBeep(700, 0.06, 'sine', 0.08);
                    if (onSimulateWeather) onSimulateWeather(p.id);
                  }}
                  className={`px-3 py-1.5 rounded-xl text-xs font-mono font-medium flex items-center gap-1.5 transition-all cursor-pointer border ${
                    isSelected
                      ? 'bg-slate-800 text-white border-cyan-400 shadow-lg shadow-cyan-500/20'
                      : `bg-slate-900/80 text-slate-300 border-slate-800 ${p.border} hover:bg-slate-800`
                  }`}
                >
                  <Icon className={`w-3.5 h-3.5 ${p.color}`} />
                  {p.label}
                </button>
              );
            })}
          </div>
        </div>
      </div>
    </div>
  );
};
