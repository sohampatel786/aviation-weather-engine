import React, { useState, useEffect } from 'react';
import { AuthProvider } from './context/AuthContext';
import { ToastProvider } from './components/Toast';
import { Navbar } from './components/Navbar';
import { AuthModal } from './components/AuthModal';
import { SingleAirportRisk } from './components/SingleAirportRisk';
import { RoutePlanner } from './components/RoutePlanner';
import { FlightHistoryLog } from './components/FlightHistoryLog';
import { AirportManager } from './components/AirportManager';
import { AircraftManager } from './components/AircraftManager';
import { TacticalAeroMap } from './components/TacticalAeroMap';
import { airportApi } from './api/airportApi';

function Dashboard() {
  const [activeTab, setActiveTab] = useState('single');
  const [authModalOpen, setAuthModalOpen] = useState(false);
  const [airports, setAirports] = useState([]);
  const [activeIcao, setActiveIcao] = useState('VIDP');

  useEffect(() => {
    airportApi.getAll().then(setAirports).catch(() => {});
  }, []);

  const handleSelectFromMap = (icao) => {
    setActiveIcao(icao);
    setActiveTab('single');
  };

  return (
    <div className="min-h-screen flex flex-col bg-[#070b14] text-slate-100 font-sans selection:bg-cyan-500 selection:text-slate-950">
      {/* Cockpit Top Navigation Bar */}
      <Navbar
        activeTab={activeTab}
        onSelectTab={setActiveTab}
        onOpenAuthModal={() => setAuthModalOpen(true)}
      />

      {/* Main Tab Content */}
      <main className="flex-1 max-w-7xl w-full mx-auto px-4 lg:px-8 py-6">
        {activeTab === 'single' && (
          <SingleAirportRisk initialIcao={activeIcao} />
        )}
        {activeTab === 'map' && (
          <div className="space-y-6">
            <TacticalAeroMap
              airports={airports}
              activeIcao={activeIcao}
              onSelectAirport={handleSelectFromMap}
            />
          </div>
        )}
        {activeTab === 'route' && <RoutePlanner airports={airports} />}
        {activeTab === 'history' && (
          <FlightHistoryLog onReEvaluate={() => setActiveTab('single')} />
        )}
        {activeTab === 'airports' && (
          <AirportManager onSelectAirportForInspection={handleSelectFromMap} />
        )}
        {activeTab === 'fleet' && <AircraftManager />}
      </main>

      {/* Cockpit Footer */}
      <footer className="border-t border-slate-800/80 bg-[#060911] py-6 px-4 lg:px-8 mt-12 text-xs text-slate-400">
        <div className="max-w-7xl mx-auto flex flex-col md:flex-row items-center justify-between gap-4">
          <div className="flex items-center gap-2">
            <span className="w-2 h-2 rounded-full bg-cyan-400 animate-pulse shadow-[0_0_8px_rgba(0,212,255,0.8)]" />
            <span className="font-bold text-slate-200 tracking-wide">
              AeroRisk Aviation Weather & Route Risk Platform
            </span>
          </div>

          <div className="flex flex-wrap items-center justify-center gap-2 font-mono text-[10px]">
            <span className="px-2 py-1 rounded-lg bg-slate-900 border border-slate-800 text-slate-300">Spring Boot 3.2.5</span>
            <span className="px-2 py-1 rounded-lg bg-slate-900 border border-slate-800 text-slate-300">JWT Stateless RBAC</span>
            <span className="px-2 py-1 rounded-lg bg-slate-900 border border-slate-800 text-slate-300">Live NOAA METAR Feed</span>
            <span className="px-2 py-1 rounded-lg bg-slate-900 border border-slate-800 text-slate-300">Haversine Geodesic Engine</span>
            <span className="px-2 py-1 rounded-lg bg-cyan-950/80 border border-cyan-500/40 text-cyan-300 font-bold">120+ Indian & Global Hubs</span>
          </div>
        </div>
      </footer>

      {/* Auth Modal */}
      <AuthModal isOpen={authModalOpen} onClose={() => setAuthModalOpen(false)} />
    </div>
  );
}

export default function App() {
  return (
    <AuthProvider>
      <ToastProvider>
        <Dashboard />
      </ToastProvider>
    </AuthProvider>
  );
}
