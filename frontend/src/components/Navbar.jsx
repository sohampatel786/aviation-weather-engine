import React, { useState, useEffect } from 'react';
import { useAuth } from '../context/AuthContext';
import {
  Compass,
  Plane,
  Route,
  Building2,
  User,
  LogOut,
  Shield,
  History,
  Activity,
  MapPin,
} from 'lucide-react';
import { cockpitAudio } from '../utils/cockpitAudio';

const NAV_ITEMS = [
  { id: 'single', label: 'Weather HUD & Wind Vector', icon: Compass },
  { id: 'map', label: 'Tactical Corridor Map', icon: MapPin },
  { id: 'route', label: 'Route Risk Engine', icon: Route },
  { id: 'history', label: 'Flight Logs', icon: History },
  { id: 'airports', label: 'Airports (120+)', icon: Building2 },
  { id: 'fleet', label: 'Fleet Registry', icon: Plane },
];

export const Navbar = ({ activeTab, onSelectTab, onOpenAuthModal }) => {
  const { user, isAdmin, isAuthenticated, logout, quickDemoLogin } = useAuth();
  const [online, setOnline] = useState(true);

  // Periodic heartbeat to test backend health
  useEffect(() => {
    const check = () =>
      fetch('/api/airports')
        .then((r) => setOnline(r.ok))
        .catch(() => setOnline(false));

    check();
    const timer = setInterval(check, 30000);
    return () => clearInterval(timer);
  }, []);

  const handleTabClick = (id) => {
    cockpitAudio.playBeep(700, 0.04, 'sine', 0.05);
    onSelectTab(id);
  };

  return (
    <header className="sticky top-0 z-40 bg-[#080d19]/90 backdrop-blur-xl border-b border-slate-800/80 px-4 lg:px-8 py-3 shadow-2xl">
      <div className="max-w-7xl mx-auto flex flex-col md:flex-row md:items-center justify-between gap-3">
        {/* Brand */}
        <div className="flex items-center justify-between">
          <div className="flex items-center gap-3">
            <div className="relative p-2 bg-gradient-to-br from-cyan-400 via-cyan-500 to-blue-600 rounded-xl shadow-lg shadow-cyan-500/20 flex items-center justify-center">
              <Plane className="w-5 h-5 text-slate-950 -rotate-45" />
              <div className="absolute -top-1 -right-1 w-2.5 h-2.5 bg-emerald-400 rounded-full animate-ping" />
            </div>
            <div>
              <div className="flex items-center gap-2">
                <h1 className="text-base font-extrabold text-slate-100 tracking-wider font-sans">
                  AERORISK <span className="text-cyan-400 font-mono text-xs font-normal">HUD</span>
                </h1>
                <span className="text-[9px] font-mono font-bold px-1.5 py-0.5 bg-cyan-950/70 text-cyan-300 border border-cyan-500/30 rounded-md tracking-widest uppercase">
                  v2.0 PRO
                </span>
              </div>
              <p className="text-[10px] text-slate-400 font-mono hidden sm:block tracking-tight">
                Live NOAA METAR • Dynamic Wind Particles • Crosswind Telemetry
              </p>
            </div>
          </div>

          <div className="flex items-center gap-1.5 md:hidden text-[10px] font-mono text-slate-400">
            <span className={`w-2 h-2 rounded-full ${online ? 'bg-emerald-400 animate-pulse' : 'bg-rose-500'}`} />
            {online ? 'ONLINE' : 'OFFLINE'}
          </div>
        </div>

        {/* Navigation Tabs */}
        <nav className="flex items-center gap-1.5 overflow-x-auto py-1 scrollbar-none">
          {NAV_ITEMS.map(({ id, label, icon: Icon }) => {
            const active = activeTab === id;
            return (
              <button
                key={id}
                onClick={() => handleTabClick(id)}
                className={`px-3.5 py-2 rounded-xl text-xs font-semibold flex items-center gap-2 transition-all whitespace-nowrap cursor-pointer ${
                  active
                    ? 'bg-gradient-to-r from-cyan-950/80 to-blue-950/80 border border-cyan-400/50 text-cyan-300 shadow-lg shadow-cyan-500/10'
                    : 'text-slate-400 hover:text-slate-100 hover:bg-slate-900/60 border border-transparent'
                }`}
              >
                <Icon className={`w-4 h-4 ${active ? 'text-cyan-400' : 'text-slate-500'}`} />
                {label}
              </button>
            );
          })}
        </nav>

        {/* Auth & Backend Health Indicator */}
        <div className="flex items-center gap-3">
          <div className="hidden md:flex items-center gap-2 px-3 py-1.5 bg-slate-900/90 border border-slate-800 rounded-xl text-[11px] font-mono shadow-inner">
            <Activity className={`w-3.5 h-3.5 ${online ? 'text-emerald-400 animate-pulse' : 'text-rose-500'}`} />
            <span className="text-slate-300">{online ? 'API: Spring Boot (8080)' : 'API Offline'}</span>
          </div>

          {isAuthenticated ? (
            <div className="flex items-center gap-2">
              <div className="flex items-center gap-2 px-3 py-1.5 bg-slate-900 border border-slate-800 rounded-xl shadow-inner">
                <div className="w-6 h-6 rounded-lg bg-cyan-500/20 text-cyan-400 flex items-center justify-center font-bold text-xs font-mono">
                  {user.username[0].toUpperCase()}
                </div>
                <div className="text-left">
                  <div className="text-xs font-bold text-slate-200 leading-none">{user.username}</div>
                  <span className={`text-[9px] font-mono font-semibold px-1 rounded inline-block mt-0.5 ${
                    isAdmin ? 'bg-amber-500/20 text-amber-300' : 'bg-cyan-500/20 text-cyan-300'
                  }`}>
                    {user.role}
                  </span>
                </div>
              </div>
              <button
                onClick={logout}
                className="p-2 text-slate-400 hover:text-rose-400 hover:bg-rose-950/40 rounded-xl transition-all cursor-pointer"
                title="Logout"
              >
                <LogOut className="w-4 h-4" />
              </button>
            </div>
          ) : (
            <div className="flex items-center gap-1.5">
              <button
                onClick={onOpenAuthModal}
                className="px-3.5 py-1.5 bg-gradient-to-r from-cyan-500 to-blue-600 hover:from-cyan-400 hover:to-blue-500 text-slate-950 font-bold text-xs rounded-xl flex items-center gap-1.5 shadow-md shadow-cyan-500/20 cursor-pointer transition-all"
              >
                <User className="w-3.5 h-3.5" /> Sign In
              </button>
              <button
                onClick={() => quickDemoLogin('admin')}
                className="hidden sm:flex items-center gap-1 px-2.5 py-1.5 bg-slate-900/90 hover:bg-slate-800 border border-slate-700 text-amber-400 rounded-xl text-[11px] font-semibold transition-all cursor-pointer"
                title="Quick Admin Login"
              >
                <Shield className="w-3 h-3 text-amber-400" /> Demo Admin
              </button>
            </div>
          )}
        </div>
      </div>
    </header>
  );
};
