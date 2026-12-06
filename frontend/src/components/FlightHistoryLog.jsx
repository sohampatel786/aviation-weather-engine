import React, { useState, useEffect, useCallback } from 'react';
import { riskApi } from '../api/riskApi';
import { FlightDispatchBriefing } from './FlightDispatchBriefing';
import { useToast } from './Toast';
import { History, Search, FileText, RefreshCw, ChevronLeft, ChevronRight } from 'lucide-react';

export const FlightHistoryLog = () => {
  const { showToast } = useToast();
  const [history, setHistory] = useState([]);
  const [loading, setLoading] = useState(true);
  const [icaoFilter, setIcaoFilter] = useState('');
  const [page, setPage] = useState(0);
  const [totalPages, setTotalPages] = useState(1);
  const [selectedBriefing, setSelectedBriefing] = useState(null);

  const loadHistory = useCallback(async (targetIcao = icaoFilter, targetPage = page) => {
    setLoading(true);
    try {
      const data = await riskApi.getHistory(targetIcao || null, targetPage, 15);
      setHistory(data.content || []);
      setTotalPages(data.totalPages || 1);
    } catch { showToast('Failed to load flight history', 'error'); }
    finally { setLoading(false); }
  }, [icaoFilter, page, showToast]);

  useEffect(() => { loadHistory(icaoFilter, page); }, [loadHistory, icaoFilter, page]);

  const handleSearch = (e) => { e.preventDefault(); setPage(0); loadHistory(icaoFilter, 0); };
  const clearFilter = () => { setIcaoFilter(''); setPage(0); loadHistory('', 0); };

  return (
    <div className="space-y-6">
      {/* Controls Card */}
      <div className="bg-[#111a2e] border border-slate-800 rounded-2xl p-5 shadow-xl">
        <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-4 pb-4 border-b border-slate-800">
          <div>
            <h2 className="text-xl font-bold text-slate-100 flex items-center gap-2"><History className="w-5 h-5 text-cyan-400" /> Flight Risk Assessment & Audit Log</h2>
            <p className="text-xs text-slate-400 mt-1">Historical evaluations persisted in MySQL. Inspect past atmospheric data and generate dispatch briefings.</p>
          </div>
          <button onClick={() => loadHistory(icaoFilter, page)} className="px-3.5 py-2 bg-slate-800 hover:bg-slate-700 text-slate-200 text-xs font-semibold rounded-xl flex items-center gap-1.5 self-start sm:self-auto"><RefreshCw className={`w-3.5 h-3.5 ${loading ? 'animate-spin' : ''}`} /> Refresh</button>
        </div>

        <form onSubmit={handleSearch} className="pt-4 flex gap-2">
          <div className="relative flex-1">
            <input type="text" placeholder="Filter by ICAO (e.g. VIDP, VABB)..." value={icaoFilter} onChange={(e) => setIcaoFilter(e.target.value.toUpperCase())} className="w-full bg-slate-900 border border-slate-800 rounded-xl px-4 py-2.5 pl-10 text-sm font-mono text-slate-100 placeholder-slate-500 focus:outline-none focus:border-cyan-500" maxLength={4} />
            <Search className="w-4 h-4 text-slate-500 absolute left-3.5 top-3.5 pointer-events-none" />
          </div>
          <button type="submit" className="px-4 py-2.5 bg-cyan-500 hover:bg-cyan-400 text-slate-950 font-bold text-xs rounded-xl shadow-lg">Filter</button>
          {icaoFilter && <button type="button" onClick={clearFilter} className="px-3 py-2.5 bg-slate-800 hover:bg-slate-700 text-slate-300 text-xs font-semibold rounded-xl">Clear</button>}
        </form>
      </div>

      {/* History Table */}
      <div className="bg-[#111a2e] border border-slate-800 rounded-2xl overflow-hidden shadow-xl">
        <div className="overflow-x-auto">
          <table className="w-full text-left text-xs text-slate-300">
            <thead className="bg-slate-950/80 text-slate-400 uppercase font-semibold border-b border-slate-800">
              <tr>
                <th className="py-3.5 px-4">Timestamp (UTC)</th>
                <th className="py-3.5 px-4 font-mono">Airport</th>
                <th className="py-3.5 px-4">Aircraft</th>
                <th className="py-3.5 px-4">Crosswind</th>
                <th className="py-3.5 px-4">Density Altitude</th>
                <th className="py-3.5 px-4">Runway</th>
                <th className="py-3.5 px-4 text-right">Actions</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-slate-800/60 font-medium">
              {loading ? (
                <tr><td colSpan="7" className="py-8 text-center text-slate-500">Loading...</td></tr>
              ) : history.length === 0 ? (
                <tr><td colSpan="7" className="py-8 text-center text-slate-500">No evaluations yet. Run a live weather check first.</td></tr>
              ) : (
                history.map((item) => {
                  const isDangerous = item.crosswindStatus === 'DANGEROUS' || item.runwaySufficiencyStatus === 'DANGEROUS' || item.runwaySufficiencyStatus === 'INSUFFICIENT';
                  const rowClass = isDangerous ? 'hover:bg-rose-950/20' : 'hover:bg-slate-900/50';

                  return (
                    <tr key={item.id} className={rowClass}>
                      <td className="py-3.5 px-4 text-slate-400 font-mono text-[11px] whitespace-nowrap">
                        {item.evaluatedAt ? new Date(item.evaluatedAt).toLocaleString('en-US', { month: 'short', day: 'numeric', hour: '2-digit', minute: '2-digit', hour12: false }) : '—'}
                      </td>
                      <td className="py-3.5 px-4">
                        <span className="font-mono font-bold text-cyan-400">{item.airportIcao || '—'}</span>
                        <div className="text-[10px] text-slate-500 truncate max-w-[140px]">{item.airportName}</div>
                      </td>
                      <td className="py-3.5 px-4 text-slate-100 font-medium">{item.aircraftName || `Profile #${item.aircraftProfileId}`}</td>
                      <td className="py-3.5 px-4">
                        <span className={`px-2 py-0.5 rounded-full text-[10px] font-bold border flex items-center gap-1.5 ${item.crosswindStatus === 'DANGEROUS' ? 'bg-rose-500/20 text-rose-400' : item.crosswindStatus === 'CAUTION' ? 'bg-amber-500/20 text-amber-400' : 'bg-emerald-500/20 text-emerald-400'}`}>
                          {item.crosswindKt != null ? item.crosswindKt + ' KT' : 'N/A'}
                        </span>
                      </td>
                      <td className="py-3.5 px-4 font-mono">
                        {item.densityAltitudeFt != null ? (
                          <span className={item.densityAltitudeFt > 3000 ? 'text-amber-400 font-bold' : 'text-slate-300'}>{item.densityAltitudeFt.toLocaleString()} FT</span>
                        ) : '—'}
                      </td>
                      <td className="py-3.5 px-4 font-mono">
                        <span className={item.runwaySufficiencyStatus === 'INSUFFICIENT' ? 'text-rose-400' : 'text-emerald-400'}>{item.runwaySufficiencyStatus}</span>
                      </td>
                      <td className="py-3.5 px-4 text-right space-x-2 whitespace-nowrap">
                        <button onClick={() => setSelectedBriefing(item)} className="px-2.5 py-1 bg-cyan-950/60 hover:bg-cyan-900 border border-cyan-500/40 text-cyan-300 rounded-lg text-[11px] font-semibold flex items-center gap-1"><FileText className="w-3 h-3" /> Briefing</button>
                      </td>
                    </tr>
                  );
                })
              )}
            </tbody>
          </table>
        </div>

        {totalPages > 1 && (
          <div className="flex items-center justify-between px-4 py-3 bg-slate-950/80 border-t border-slate-800 text-xs text-slate-400">
            <div>Page {page + 1} of {totalPages}</div>
            <div className="flex gap-1">
              <button onClick={() => setPage((p) => Math.max(0, p - 1))} disabled={page === 0} className="p-1.5 bg-slate-900 hover:bg-slate-800 border border-slate-700 rounded-lg disabled:opacity-40"><ChevronLeft className="w-4 h-4" /></button>
              <button onClick={() => setPage((p) => Math.min(totalPages - 1, p + 1))} disabled={page >= totalPages - 1} className="p-1.5 bg-slate-900 hover:bg-slate-800 border border-slate-700 rounded-lg disabled:opacity-40"><ChevronRight className="w-4 h-4" /></button>
            </div>
          </div>
        )}
      </div>

      {/* Briefing Modal */}
      {selectedBriefing && <FlightDispatchBriefing evaluation={selectedBriefing} onClose={() => setSelectedBriefing(null)} />}
    </div>
  );
};