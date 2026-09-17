import apiClient from './apiClient';

export const authApi = {
  // Login with username and password
  login: async (username, password) => {
    const { data } = await apiClient.post('/auth/login', { username, password });
    return data;
  },

  // Register a new pilot or admin account
  register: async (username, password, role = 'USER') => {
    const { data } = await apiClient.post('/auth/register', { username, password, role });
    return data;
  },

  // Fetch authenticated user profile
  getCurrentUser: async () => {
    const { data } = await apiClient.get('/auth/me');
    return data;
  },
};
