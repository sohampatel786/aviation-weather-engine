import React, { useState, useEffect } from 'react';
import { aircraftApi } from '../api/aircraftApi';
import { useAuth } from '../context/AuthContext';
import { useToast } from './Toast';
import { Plane, Plus, Edit2, Trash2, Lock, X, Check, Gauge, Wind, Droplets } from 'lucide-react';

export const AircraftManager = () => {
  const { isAdmin } = useAuth();
  const { showToast } = useToast();

  const [aircraftList, setAircraftList] = useState([]);
  const [loading, setLoading] = useState(true);

  const [isModalOpen, setIsModalOpen] = useState(false);
  const [editingAircraft, setEditingAircraft] = useState(null);
  const [formData, setFormData] = useState({ name: '', maxCrosswindKt: 15, minVisibilitySm: 3.0, requiredRunwayLengthFt: 1600 });

  const loadAircraft = async () => {
    try {
      const data = await aircraftApi.getAll();
      setAircraftList(data);
    } catch { showToast('Failed to load fleet.', 'error'); }
    finally { setLoading(false); }
  };

  useEffect(() => { loadAircraft(); }, []);

  const openCreate = () => {
    setEditingAircraft(null);
    setFormData({ name: '', maxCrosswindKt: 15, minVisibilitySm: 3.0, requiredRunwayLengthFt: 1600 });
    setIsModalOpen(true);
  };

  const openEdit = (aircraft) => {
    setEditingAircraft(aircraft);
    setFormData({ ...aircraft });
    setIsModalOpen(true);
  };

  const closeModal = () => { setIsModalOpen(false); setEditingAircraft(null); };

  const handleSave = async (e) => {
    e.preventDefault();
    try {
      const payload = {
        name: formData.name.trim(),
        maxCrosswindKt: parseInt(formData.maxCrosswindKt),
        minVisibilitySm: parseFloat(formData.minVisibilitySm),
        requiredRunwayLengthFt: parseFloat(formData.requiredRunwayLengthFt),
      };
      if (editingAircraft) {
        await aircraftApi.update(editingAircraft.id, payload);
        showToast(`Aircraft ${payload.name} updated.`, 'success');
      } else {
        await aircraftApi.create(payload);
        showToast(`Aircraft ${payload.name} created.`, 'success');
      }
      closeModal();
      loadAircraft();
    } catch (err) {
      showToast(err.response?.data?.message || 'Operation failed (Admin only)', 'error');
    }
  };

  const handleDelete = async (aircraft) => {
    if (!window.confirm(`Delete aircraft ${aircraft.name}?`)) return;
    try {
      await aircraftApi.delete(aircraft.id);
      showToast(`Aircraft ${aircraft.name} deleted.`, 'success');
      loadAircraft();
    } catch (err) {
      showToast(err.response?.data?.message || 'Delete failed (Admin only)', 'error');
    }
  };

  const getCat = (a) => {
    if (a.maxCrosswindKt >= 30) return { label: 'AIRLINER', color: 'bg-blue-500/20 text-blue-400 border-blue-500/40' };
    if (a.maxCrosswindKt >= 20) return { label: 'TURBOPROP', color: 'bg-cyan-500/20 text-cyan-400 border-cyan-500/40' };
    return { label: 'GA / TRAINER', color: 'bg-emerald-500/20 text-emerald-400 border-emerald-500/40' };
  };

  return (
    <div className="space-y-6">
      {/* Banner */}
      <div className="bg-[#111a2e] border border-slate-800 rounded-2xl p-5 shadow-xl">
        <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-4 pb-4 border-b border-slate-800">
          <div>
            <h2 className="text-xl font-bold text-slate-100 flex items-center gap-2"><Plane className="w-5 h-5 text-cyan-400" /> Aircraft Performance Fleet Registry</h2>
            <p className="text-xs text-slate-400 mt-1">Aircraft performance baselines used for crosswind and runway sufficiency analysis.</p>
          </div>

          {isAdmin ? (
            <button onClick={openCreate} className="px-4 py-2 bg-gradient-to-r from-cyan-500 to-blue-600 text-slate-950 font-bold text-xs rounded-xl shadow-lg flex items-center gap-1.5">
              <Plus className="w-4 h-4" /> Add Aircraft
            </button>
          ) : (
            <div className="flex items-center gap-2 px-3 py-1.5 bg-slate-900 border border-slate-800 rounded-xl text-xs text-slate-400 font-medium">
              <Lock className="w-3.5 h-3.5 text-amber-400" /> Admin login required to edit
            </div>
          )}
        </div>
      </div>

      {/* Grid */}
      <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-4">
        {loading ? (
          <div className="col-span-full py-12 text-center text-slate-500">Loading fleet registry...</div>
        ) : (
          aircraftList.map((a) => {
            const cat = getCat(a);
            return (
              <div key={a.id} className="bg-[#111a2e] border border-slate-800 rounded-2xl p-5 shadow-lg flex flex-col justify-between">
                <div>
                  <div className="flex items-start justify-between pb-4 border-b border-slate-800">
                    <div className="flex items-center gap-3">
                      <div className="p-2.5 bg-slate-900 border border-slate-800 rounded-xl"><Plane className="w-5 h-5 text-cyan-400" /></div>
                      <div>
                        <h3 className="font-bold text-slate-100 text-sm">{a.name}</h3>
                        <span className={`px-2 py-0.5 rounded-full text-[10px] font-bold border ${cat.color}`}>{cat.label}</span>
                      </div>
                    </div>
                    {isAdmin && (
                      <div className="flex gap-1.5">
                        <button onClick={() => openEdit(a)} className="p-1.5 bg-slate-800 hover:bg-slate-700 text-slate-300 rounded-lg"><Edit2 className="w-3.5 h-3.5" /></button>
                        <button onClick={() => handleDelete(a)} className="p-1.5 bg-rose-950/60 hover:bg-rose-900 border border-rose-500/30 text-rose-400 rounded-lg"><Trash2 className="w-3.5 h-3.5" /></button>
                      </div>
                    )}
                  </div>

                  <div className="grid grid-cols-3 gap-3 mt-4">
                    <div className="bg-slate-900/80 border border-slate-800 rounded-xl p-3 text-center">
                      <div className="text-[10px] text-slate-400 uppercase flex items-center justify-center gap-1 mb-1"><Wind className="w-3 h-3 text-amber-400" /> X-Wind</div>
                      <div className="font-mono font-bold text-lg text-amber-400">{a.maxCrosswindKt} KT</div>
                    </div>
                    <div className="bg-slate-900/80 border border-slate-800 rounded-xl p-3 text-center">
                      <div className="text-[10px] text-slate-400 uppercase flex items-center justify-center gap-1 mb-1"><Gauge className="w-3 h-3 text-emerald-400" /> Runway</div>
                      <div className="font-mono font-bold text-lg text-emerald-400">{a.requiredRunwayLengthFt.toLocaleString()} FT</div>
                    </div>
                    <div className="bg-slate-900/80 border border-slate-800 rounded-xl p-3 text-center">
                      <div className="text-[10px] text-slate-400 uppercase flex items-center justify-center gap-1 mb-1"><Droplets className="w-3 h-3 text-cyan-400" /> Min Vis</div>
                      <div className="font-mono font-bold text-lg text-cyan-400">{a.minVisibilitySm} SM</div>
                    </div>
                  </div>
                </div>

                <div className="pt-3 mt-4 border-t border-slate-800/50 text-[10px] text-slate-500 font-mono">ID: {a.id}</div>
              </div>
            );
          })
        )}
      </div>

      {/* Modal */}
      {isModalOpen && (
        <div className="fixed inset-0 z-50 bg-black/70 backdrop-blur-sm flex items-center justify-center p-4">
          <div className="bg-[#111a2e] border border-slate-700 rounded-2xl max-w-md w-full p-6 shadow-2xl space-y-4">
            <div className="flex items-center justify-between pb-3 border-b border-slate-800">
              <h3 className="text-base font-bold text-slate-100 flex items-center gap-2"><Plane className="w-5 h-5 text-cyan-400" /> {editingAircraft ? `Edit: ${editingAircraft.name}` : 'Add Aircraft'}</h3>
              <button onClick={closeModal} className="text-slate-400 hover:text-white"><X className="w-5 h-5" /></button>
            </div>

            <form onSubmit={handleSave} className="space-y-3 text-xs">
              <div>
                <label className="block text-slate-300 font-semibold mb-1">Aircraft Name</label>
                <input type="text" required value={formData.name} onChange={(e) => setFormData({ ...formData, name: e.target.value })} className="w-full bg-slate-900 border border-slate-800 rounded-xl px-3 py-2 text-sm text-slate-100 focus:outline-none focus:border-cyan-500" />
              </div>
              <div className="grid grid-cols-3 gap-2">
                <div>
                  <label className="block text-slate-300 font-semibold mb-1">Max X-Wind (KT)</label>
                  <input type="number" required min={0} max={60} value={formData.maxCrosswindKt} onChange={(e) => setFormData({ ...formData, maxCrosswindKt: e.target.value })} className="w-full bg-slate-900 border border-slate-800 rounded-xl px-3 py-2 font-mono text-sm text-slate-100 focus:outline-none focus:border-cyan-500" />
                </div>
                <div>
                  <label className="block text-slate-300 font-semibold mb-1">Min Vis (SM)</label>
                  <input type="number" required min={0} step={0.25} value={formData.minVisibilitySm} onChange={(e) => setFormData({ ...formData, minVisibilitySm: e.target.value })} className="w-full bg-slate-900 border border-slate-800 rounded-xl px-3 py-2 font-mono text-sm text-slate-100 focus:outline-none focus:border-cyan-500" />
                </div>
                <div>
                  <label className="block text-slate-300 font-semibold mb-1">Req Runway (FT)</label>
                  <input type="number" required min={0} value={formData.requiredRunwayLengthFt} onChange={(e) => setFormData({ ...formData, requiredRunwayLengthFt: e.target.value })} className="w-full bg-slate-900 border border-slate-800 rounded-xl px-3 py-2 font-mono text-sm text-slate-100 focus:outline-none focus:border-cyan-500" />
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