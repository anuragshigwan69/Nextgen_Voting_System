import axios from 'axios';

/** All calls to the Spring Boot REST API go through this client. */
const api = axios.create({ baseURL: import.meta.env.VITE_API_URL || '' });

// Attach the JWT to every request after login.
api.interceptors.request.use((config) => {
  const token = localStorage.getItem('token');
  if (token) config.headers.Authorization = `Bearer ${token}`;
  return config;
});

// If a logged-in request comes back 401, the token has expired: log out.
api.interceptors.response.use(
  (response) => response,
  (error) => {
    if (error.response?.status === 401 && error.config?.headers?.Authorization) {
      localStorage.removeItem('token');
      localStorage.removeItem('user');
      window.location.href = '/';
    }
    return Promise.reject(error);
  },
);

export function errorMessage(error) {
  return error.response?.data?.error || 'Something went wrong. Please try again.';
}

export function photoSrc(url) {
  return url ? (import.meta.env.VITE_API_URL || '') + url : null;
}

export default api;
