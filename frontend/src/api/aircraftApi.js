import apiClient from './apiClient';

export const aircraftApi = {
  getAll: async () => (await apiClient.get('/aircraft')).data,
  getById: async (id) => (await apiClient.get(`/aircraft/${id}`)).data,
  create: async (payload) => (await apiClient.post('/aircraft', payload)).data,
  update: async (id, payload) => (await apiClient.put(`/aircraft/${id}`, payload)).data,
  delete: async (id) => (await apiClient.delete(`/aircraft/${id}`)).data,
};
