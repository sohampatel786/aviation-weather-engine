import apiClient from './apiClient';

export const routeApi = {
  evaluateRoute: async (icaoCodes, aircraftId) =>
    (await apiClient.post('/route/evaluate', {
      icaoCodes: icaoCodes.map((c) => c.toUpperCase()),
      aircraftProfileId: aircraftId,
    })).data,
};