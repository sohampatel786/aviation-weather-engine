import apiClient from './apiClient';

/**
 * API client for emergency diversion alternate airport recommendations.
 */
export const diversionApi = {
  getAlternates: async (icao, aircraftId, radius = 350) => {
    const { data } = await apiClient.get(`/diversion/${icao.toUpperCase()}`, {
      params: { aircraftId, radius },
    });
    return data;
  },
};
