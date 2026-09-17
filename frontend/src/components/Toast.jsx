import React, { createContext, useContext, useState, useEffect } from 'react';
import { X, CheckCircle, AlertCircle, AlertTriangle, Info } from 'lucide-react';

const ToastContext = createContext(null);

const ICONS = {
  success: <CheckCircle className="w-5 h-5 text-emerald-400" />,
  warning: <AlertTriangle className="w-5 h-5 text-amber-400" />,
  error: <AlertCircle className="w-5 h-5 text-rose-400" />,
  info: <Info className="w-5 h-5 text-cyan-400" />,
};

const THEMES = {
  success: 'bg-emerald-950/90 border-emerald-500/40',
  warning: 'bg-amber-950/90 border-amber-500/40',
  error: 'bg-rose-950/90 border-rose-500/40',
  info: 'bg-cyan-950/90 border-cyan-500/40',
};

const ToastItem = ({ message, type = 'info', onClose }) => {
  useEffect(() => {
    const timer = setTimeout(onClose, 5000);
    return () => clearTimeout(timer);
  }, [onClose]);

  return (
    <div className={`flex items-center gap-3 px-4 py-3 rounded-xl border shadow-2xl min-w-[280px] max-w-md ${THEMES[type]}`}>
      {ICONS[type]}
      <p className="text-sm text-slate-100 font-medium flex-1">{message}</p>
      <button onClick={onClose} className="text-slate-500 hover:text-slate-200 p-0.5">
        <X className="w-4 h-4" />
      </button>
    </div>
  );
};

export const ToastProvider = ({ children }) => {
  const [toasts, setToasts] = useState([]);

  const showToast = (message, type = 'info') => {
    const id = Date.now() + Math.random();
    setToasts((prev) => [...prev, { id, message, type }]);
  };

  const dismissToast = (id) => setToasts((prev) => prev.filter((t) => t.id !== id));

  return (
    <ToastContext.Provider value={{ showToast }}>
      {children}
      <div className="fixed bottom-5 right-5 z-50 flex flex-col-reverse gap-2 pointer-events-auto">
        {toasts.map((t) => (
          <ToastItem key={t.id} {...t} onClose={() => dismissToast(t.id)} />
        ))}
      </div>
    </ToastContext.Provider>
  );
};

export const useToast = () => useContext(ToastContext);
