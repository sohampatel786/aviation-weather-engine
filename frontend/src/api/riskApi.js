import apiClient from './apiClient';

export const riskApi = {
  // Evaluate single airport risk (POST)
  evaluatePost: async (icao, aircraftId) =>
    (await apiClient.post('/risk/evaluate', { icaoCode: icao.toUpperCase(), aircraftProfileId: aircraftId })).data,

  // Evaluate single airport risk (GET)
  evaluateGet: async (icao, aircraftId) =>
    (await apiClient.get(`/risk/evaluate/${icao.toUpperCase()}`, { params: { aircraftId } })).data,

  // Get historical evaluations with optional filtering
  getHistory: async (icao = null, page = 0, size = 20) => {
    const params = { page, size };
    if (icao) params.icao = icao.toUpperCase();
    return (await apiClient.get('/risk/history', { params })).data;
  },

  // Get single evaluation by ID
  getById: async (id) => (await apiClient.get(`/risk/history/${id}`)).data,
};