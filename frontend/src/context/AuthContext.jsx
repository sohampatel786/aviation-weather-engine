import React, { createContext, useContext, useState, useEffect } from 'react';
import { authApi } from '../api/authApi';

const AuthContext = createContext(null);

export const AuthProvider = ({ children }) => {
  const [user, setUser] = useState(null);
  const [token, setToken] = useState(() => localStorage.getItem('aviation_jwt_token'));
  const [loading, setLoading] = useState(true);
  const [authError, setAuthError] = useState(null);

  // Restore session from localStorage on app start
  useEffect(() => {
    const storedToken = localStorage.getItem('aviation_jwt_token');
    if (storedToken) {
      authApi.getCurrentUser()
        .then(setUser)
        .catch(() => {
          localStorage.removeItem('aviation_jwt_token');
          setToken(null);
        });
    }
    setLoading(false);
  }, []);

  const login = async (username, password) => {
    setAuthError(null);
    try {
      const { token, id, username: un, role } = await authApi.login(username, password);
      localStorage.setItem('aviation_jwt_token', token);
      setToken(token);
      setUser({ id, username: un, role });
      return { success: true };
    } catch (err) {
      const msg = err.response?.data?.message || 'Invalid credentials';
      setAuthError(msg);
      return { success: false, error: msg };
    }
  };

  const register = async (username, password, role = 'USER') => {
    setAuthError(null);
    try {
      const { token, id, username: un, role: r } = await authApi.register(username, password, role);
      localStorage.setItem('aviation_jwt_token', token);
      setToken(token);
      setUser({ id, username: un, role: r });
      return { success: true };
    } catch (err) {
      const msg = err.response?.data?.message || 'Registration failed';
      setAuthError(msg);
      return { success: false, error: msg };
    }
  };

  const quickDemoLogin = async (type) => login(type === 'admin' ? 'admin' : 'user', type === 'admin' ? 'admin123' : 'password123');

  const logout = () => {
    localStorage.removeItem('aviation_jwt_token');
    setToken(null);
    setUser(null);
    setAuthError(null);
  };

  return (
    <AuthContext.Provider value={{
      user, token, role: user?.role, isAdmin: user?.role === 'ADMIN',
      isAuthenticated: !!user, loading, authError,
      login, register, quickDemoLogin, logout,
    }}>
      {children}
    </AuthContext.Provider>
  );
};

export const useAuth = () => {
  const ctx = useContext(AuthContext);
  if (!ctx) throw new Error('useAuth must be used within AuthProvider');
  return ctx;
};