import axios from 'axios';

// Base Axios instance configured with API prefix and 15s timeout
const apiClient = axios.create({
  baseURL: '/api',
  headers: { 'Content-Type': 'application/json' },
  timeout: 15000,
});

// Request interceptor: Attach JWT Bearer token to every outgoing request if present
apiClient.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem('aviation_jwt_token');
    if (token) {
      config.headers.Authorization = `Bearer ${token}`;
    }
    return config;
  },
  (error) => Promise.reject(error)
);

// Response interceptor: Handle 401s by cleaning up expired tokens
apiClient.interceptors.response.use(
  (response) => response,
  (error) => {
    if (error.response?.status === 401) {
      // Clear expired or invalid token from storage
      localStorage.removeItem('aviation_jwt_token');
    }
    return Promise.reject(error);
  }
);

export default apiClient;
