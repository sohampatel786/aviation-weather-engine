import apiClient from './apiClient';

export const airportApi = {
  getAll: async () => (await apiClient.get('/airports')).data,
  getById: async (id) => (await apiClient.get(`/airports/${id}`)).data,
  getByIcao: async (icao) => (await apiClient.get(`/airports/icao/${icao.toUpperCase()}`)).data,
  create: async (payload) => (await apiClient.post('/airports', payload)).data,
  update: async (id, payload) => (await apiClient.put(`/airports/${id}`, payload)).data,
  delete: async (id) => (await apiClient.delete(`/airports/${id}`)).data,
};
