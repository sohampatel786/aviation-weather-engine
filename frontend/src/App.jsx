import React, { useState } from 'react';
import { AuthProvider } from './context/AuthContext';
import { ToastProvider } from './components/Toast';
import { Navbar } from './components/Navbar';
import { AuthModal } from './components/AuthModal';
import { SingleAirportRisk } from './components/SingleAirportRisk';
import { RoutePlanner } from './components/RoutePlanner';
import { FlightHistoryLog } from './components/FlightHistoryLog';
import { AirportManager } from './components/AirportManager';
import { AircraftManager } from './components/AircraftManager';

function Dashboard() {
  const [activeTab, setActiveTab] = useState('single');
  const [authModalOpen, setAuthModalOpen] = useState(false);

  return (
    <div className="min-h-screen flex flex-col bg-[#0b1220] text-slate-100 font-sans selection:bg-cyan-500 selection:text-slate-950">
      {/* Top Cockpit Navbar */}
      <Navbar
        activeTab={activeTab}
        onSelectTab={setActiveTab}
        onOpenAuthModal={() => setAuthModalOpen(true)}
      />

      {/* Main Tab Content */}
      <main className="flex-1 max-w-7xl w-full mx-auto px-4 lg:px-8 py-6">
        {activeTab === 'single' && <SingleAirportRisk />}
        {activeTab === 'route' && <RoutePlanner />}
        {activeTab === 'history' && <FlightHistoryLog onReEvaluate={() => setActiveTab('single')} />}
        {activeTab === 'airports' && <AirportManager onSelectAirportForInspection={() => setActiveTab('single')} />}
        {activeTab === 'fleet' && <AircraftManager />}
      </main>

      {/* Footer */}
      <footer className="border-t border-slate-800/80 bg-[#080d17] py-6 px-4 lg:px-8 mt-12 text-xs text-slate-400">
        <div className="max-w-7xl mx-auto flex flex-col md:flex-row items-center justify-between gap-4">
          <div className="flex items-center gap-2">
            <span className="w-2 h-2 rounded-full bg-cyan-400 animate-pulse" />
            <span className="font-bold text-slate-200">Aviation Weather & Route Risk Engine</span>
          </div>

          <div className="flex flex-wrap items-center justify-center gap-2 font-mono text-[10px]">
            <span className="px-2 py-1 rounded bg-slate-900 border border-slate-800 text-slate-300">Spring Boot 3.2.5</span>
            <span className="px-2 py-1 rounded bg-slate-900 border border-slate-800 text-slate-300">Spring Security JWT</span>
            <span className="px-2 py-1 rounded bg-slate-900 border border-slate-800 text-slate-300">MySQL 8.x + Hibernate</span>
            <span className="px-2 py-1 rounded bg-slate-900 border border-slate-800 text-slate-300">Live NOAA METAR API</span>
            <span className="px-2 py-1 rounded bg-cyan-950/60 border border-cyan-500/40 text-cyan-300 font-bold">120+ Indian Airports</span>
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
