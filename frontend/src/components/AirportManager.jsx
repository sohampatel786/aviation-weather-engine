import React, { useState, useEffect } from 'react';
import { airportApi } from '../api/airportApi';
import { useAuth } from '../context/AuthContext';
import { useToast } from './Toast';
import { Building2, Plus, Edit2, Trash2, Search, Lock, Compass, X, Check } from 'lucide-react';

export const AirportManager = ({ onSelectAirportForInspection }) => {
  const { isAdmin } = useAuth();
  const { showToast } = useToast();

  const [airports, setAirports] = useState([]);
  const [searchTerm, setSearchTerm] = useState('');
  const [loading, setLoading] = useState(true);

  const [isModalOpen, setIsModalOpen] = useState(false);
  const [editingAirport, setEditingAirport] = useState(null);
  const [formData, setFormData] = useState({ icaoCode: '', name: '', elevationFt: 1000, runwayHeading: 90, runwayLengthFt: 8000 });

  const loadAirports = async () => {
    try {
      const data = await airportApi.getAll();
      setAirports(data);
    } catch { showToast('Failed to load airport list.', 'error'); }
    finally { setLoading(false); }
  };

  useEffect(() => { loadAirports(); }, []);

  const openCreate = () => {
    setEditingAirport(null);
    setFormData({ icaoCode: '', name: '', elevationFt: 1000, runwayHeading: 90, runwayLengthFt: 8000 });
    setIsModalOpen(true);
  };

  const openEdit = (airport) => {
    setEditingAirport(airport);
    setFormData({ ...airport });
    setIsModalOpen(true);
  };

  const closeModal = () => { setIsModalOpen(false); setEditingAirport(null); };

  const handleSave = async (e) => {
    e.preventDefault();
    try {
      const payload = {
        icaoCode: formData.icaoCode.toUpperCase().trim(),
        name: formData.name.trim(),
        elevationFt: parseFloat(formData.elevationFt),
        runwayHeading: parseInt(formData.runwayHeading),
        runwayLengthFt: parseFloat(formData.runwayLengthFt),
      };
      if (editingAirport) {
        await airportApi.update(editingAirport.id, payload);
        showToast(`Airport ${payload.icaoCode} updated.`, 'success');
      } else {
        await airportApi.create(payload);
        showToast(`Airport ${payload.icaoCode} created.`, 'success');
      }
      closeModal();
      loadAirports();
    } catch (err) {
      showToast(err.response?.data?.message || 'Operation failed (Admin only)', 'error');
    }
  };

  const handleDelete = async (airport) => {
    if (!window.confirm(`Delete airport ${airport.icaoCode} (${airport.name})?`)) return;
    try {
      await airportApi.delete(airport.id);
      showToast(`Airport ${airport.icaoCode} deleted.`, 'success');
      loadAirports();
    } catch (err) {
      showToast(err.response?.data?.message || 'Delete failed (Admin only)', 'error');
    }
  };

  const filtered = airports.filter(
    (a) => a.icaoCode.toLowerCase().includes(searchTerm.toLowerCase()) || a.name.toLowerCase().includes(searchTerm.toLowerCase())
  );

  return (
    <div className="space-y-6">
      {/* Banner */}
      <div className="bg-[#111a2e] border border-slate-800 rounded-2xl p-5 shadow-xl">
        <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-4 pb-4 border-b border-slate-800">
          <div>
            <h2 className="text-xl font-bold text-slate-100 flex items-center gap-2"><Building2 className="w-5 h-5 text-cyan-400" /> Airport & Runway Facility Database</h2>
            <p className="text-xs text-slate-400 mt-1">Directory of worldwide & Indian airports ({airports.length} total). Admin required to modify.</p>
          </div>

          {isAdmin ? (
            <button onClick={openCreate} className="px-4 py-2 bg-gradient-to-r from-cyan-500 to-blue-600 text-slate-950 font-bold text-xs rounded-xl shadow-lg flex items-center gap-1.5">
              <Plus className="w-4 h-4" /> Add Airport
            </button>
          ) : (
            <div className="flex items-center gap-2 px-3 py-1.5 bg-slate-900 border border-slate-800 rounded-xl text-xs text-slate-400">
              <Lock className="w-3.5 h-3.5 text-amber-400" /> Admin login required to edit
            </div>
          )}
        </div>

        <div className="pt-4 relative">
          <input
            type="text"
            placeholder="Search by ICAO or airport name..."
            value={searchTerm}
            onChange={(e) => setSearchTerm(e.target.value)}
            className="w-full bg-slate-900 border border-slate-800 rounded-xl px-4 py-2.5 pl-10 text-sm text-slate-100 placeholder-slate-500 focus:outline-none focus:border-cyan-500"
          />
          <Search className="w-4 h-4 text-slate-500 absolute left-3.5 top-7 pointer-events-none" />
        </div>
      </div>

      {/* Table */}
      <div className="bg-[#111a2e] border border-slate-800 rounded-2xl overflow-hidden shadow-xl">
        <div className="overflow-x-auto">
          <table className="w-full text-left text-xs text-slate-300">
            <thead className="bg-slate-950/80 text-slate-400 uppercase font-semibold border-b border-slate-800">
              <tr>
                <th className="py-3.5 px-4 font-mono">ICAO</th>
                <th className="py-3.5 px-4">Airport Name</th>
                <th className="py-3.5 px-4">Elevation</th>
                <th className="py-3.5 px-4">Runway Heading</th>
                <th className="py-3.5 px-4">Runway Length</th>
                <th className="py-3.5 px-4 text-right">Actions</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-slate-800/60 font-medium">
              {loading ? (
                <tr><td colSpan="6" className="py-8 text-center text-slate-500">Loading airports...</td></tr>
              ) : filtered.length === 0 ? (
                <tr><td colSpan="6" className="py-8 text-center text-slate-500">No airports found matching search.</td></tr>
              ) : (
                filtered.map((a) => (
                  <tr key={a.id} className="hover:bg-slate-900/50">
                    <td className="py-3.5 px-4 font-mono font-bold text-cyan-400">{a.icaoCode}</td>
                    <td className="py-3.5 px-4 text-slate-100">{a.name}</td>
                    <td className="py-3.5 px-4 font-mono">{a.elevationFt.toLocaleString()} FT</td>
                    <td className="py-3.5 px-4 font-mono flex items-center gap-1"><Compass className="w-3.5 h-3.5 text-slate-400" /> {String(a.runwayHeading).padStart(3, '0')}° MAG</td>
                    <td className="py-3.5 px-4 font-mono text-slate-200">{a.runwayLengthFt.toLocaleString()} FT</td>
                    <td className="py-3.5 px-4 text-right space-x-2">
                      {onSelectAirportForInspection && (
                        <button onClick={() => onSelectAirportForInspection(a.icaoCode)} className="px-2.5 py-1 bg-cyan-950/60 hover:bg-cyan-900/80 border border-cyan-500/40 text-cyan-300 rounded-lg text-[11px] font-semibold">Inspect</button>
                      )}
                      {isAdmin && (
                        <>
                          <button onClick={() => openEdit(a)} className="p-1.5 bg-slate-800 hover:bg-slate-700 text-slate-300 rounded-lg" title="Edit"><Edit2 className="w-3.5 h-3.5" /></button>
                          <button onClick={() => handleDelete(a)} className="p-1.5 bg-rose-950/60 hover:bg-rose-900 border border-rose-500/30 text-rose-400 rounded-lg" title="Delete"><Trash2 className="w-3.5 h-3.5" /></button>
                        </>
                      )}
                    </td>
                  </tr>
                ))
              )}
            </tbody>
          </table>
        </div>
      </div>

      {/* Modal */}
      {isModalOpen && (
        <div className="fixed inset-0 z-50 bg-black/70 backdrop-blur-sm flex items-center justify-center p-4">
          <div className="bg-[#111a2e] border border-slate-700 rounded-2xl max-w-md w-full p-6 shadow-2xl space-y-4">
            <div className="flex items-center justify-between pb-3 border-b border-slate-800">
              <h3 className="text-base font-bold text-slate-100 flex items-center gap-2"><Building2 className="w-5 h-5 text-cyan-400" /> {editingAirport ? `Edit: ${editingAirport.icaoCode}` : 'Add Airport'}</h3>
              <button onClick={closeModal} className="text-slate-400 hover:text-white"><X className="w-5 h-5" /></button>
            </div>

            <form onSubmit={handleSave} className="space-y-3 text-xs">
              <div>
                <label className="block text-slate-300 font-semibold mb-1">ICAO (4 Letters)</label>
                <input type="text" required maxLength={4} value={formData.icaoCode} onChange={(e) => setFormData({ ...formData, icaoCode: e.target.value.toUpperCase() })} className="w-full bg-slate-900 border border-slate-800 rounded-xl px-3 py-2 font-mono text-sm text-slate-100 focus:outline-none focus:border-cyan-500" />
              </div>
              <div>
                <label className="block text-slate-300 font-semibold mb-1">Airport Name</label>
                <input type="text" required value={formData.name} onChange={(e) => setFormData({ ...formData, name: e.target.value })} className="w-full bg-slate-900 border border-slate-800 rounded-xl px-3 py-2 text-sm text-slate-100 focus:outline-none focus:border-cyan-500" />
              </div>
              <div className="grid grid-cols-3 gap-2">
                <div>
                  <label className="block text-slate-300 font-semibold mb-1">Elevation (ft)</label>
                  <input type="number" required value={formData.elevationFt} onChange={(e) => setFormData({ ...formData, elevationFt: e.target.value })} className="w-full bg-slate-900 border border-slate-800 rounded-xl px-3 py-2 font-mono text-sm text-slate-100 focus:outline-none focus:border-cyan-500" />
                </div>
                <div>
                  <label className="block text-slate-300 font-semibold mb-1">Heading (°)</label>
                  <input type="number" required min={0} max={360} value={formData.runwayHeading} onChange={(e) => setFormData({ ...formData, runwayHeading: e.target.value })} className="w-full bg-slate-900 border border-slate-800 rounded-xl px-3 py-2 font-mono text-sm text-slate-100 focus:outline-none focus:border-cyan-500" />
                </div>
                <div>
                  <label className="block text-slate-300 font-semibold mb-1">Length (ft)</label>
                  <input type="number" required value={formData.runwayLengthFt} onChange={(e) => setFormData({ ...formData, runwayLengthFt: e.target.value })} className="w-full bg-slate-900 border border-slate-800 rounded-xl px-3 py-2 font-mono text-sm text-slate-100 focus:outline-none focus:border-cyan-500" />
                </div>
              </div>

              <div className="flex justify-end gap-2 pt-4 border-t border-slate-800">
                <button type="button" onClick={closeModal} className="px-4 py-2 bg-slate-800 text-slate-300 rounded-xl font-semibold">Cancel</button>
                <button type="submit" className="px-4 py-2 bg-cyan-500 hover:bg-cyan-400 text-slate-950 font-bold rounded-xl shadow-lg flex items-center gap-1.5"><Check className="w-4 h-4" /> Save</button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
};