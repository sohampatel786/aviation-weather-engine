import React, { createContext, useContext, useState, useEffect } from 'react';
import { authApi } from '../api/authApi';

const AuthContext = createContext(null);

/**
 * Authentication Context Provider
 * Manages user session, JWT storage in localStorage, and login/register actions.
 */
export const AuthProvider = ({ children }) => {
  const [user, setUser] = useState(null);
  const [token, setToken] = useState(() => localStorage.getItem('aviation_jwt_token'));
  const [loading, setLoading] = useState(true);
  const [authError, setAuthError] = useState(null);

  // Restore session from localStorage on initial page load
  useEffect(() => {
    const storedToken = localStorage.getItem('aviation_jwt_token');
    if (storedToken) {
      authApi.getCurrentUser()
        .then((userData) => {
          setUser(userData);
          setLoading(false);
        })
        .catch(() => {
          // Token is expired or invalid — clear it
          localStorage.removeItem('aviation_jwt_token');
          setToken(null);
          setUser(null);
          setLoading(false);
        });
    } else {
      setLoading(false);
    }
  }, []);

  // Login with username and password
  const login = async (username, password) => {
    setAuthError(null);
    try {
      const data = await authApi.login(username, password);
      localStorage.setItem('aviation_jwt_token', data.token);
      setToken(data.token);
      setUser({ id: data.id, username: data.username, role: data.role });
      return { success: true };
    } catch (err) {
      const message = err.response?.data?.message || 'Invalid username or password';
      setAuthError(message);
      return { success: false, error: message };
    }
  };

  // Register a new user
  const register = async (username, password, role = 'USER') => {
    setAuthError(null);
    try {
      const data = await authApi.register(username, password, role);
      localStorage.setItem('aviation_jwt_token', data.token);
      setToken(data.token);
      setUser({ id: data.id, username: data.username, role: data.role });
      return { success: true };
    } catch (err) {
      const message = err.response?.data?.message || 'Registration failed';
      setAuthError(message);
      return { success: false, error: message };
    }
  };

  // Quick 1-click login for demonstration purposes
  const quickDemoLogin = async (type) => {
    if (type === 'admin') {
      return login('admin', 'admin123');
    }
    return login('user', 'password123');
  };

  // Sign out and clear stored session
  const logout = () => {
    localStorage.removeItem('aviation_jwt_token');
    setToken(null);
    setUser(null);
    setAuthError(null);
  };

  return (
    <AuthContext.Provider value={{
      user,
      token,
      role: user?.role,
      isAdmin: user?.role === 'ADMIN',
      isAuthenticated: !!user,
      loading,
      authError,
      login,
      register,
      quickDemoLogin,
      logout,
    }}>
      {children}
    </AuthContext.Provider>
  );
};

export const useAuth = () => {
  const ctx = useContext(AuthContext);
  if (!ctx) {
    throw new Error('useAuth must be used within an AuthProvider');
  }
  return ctx;
};
