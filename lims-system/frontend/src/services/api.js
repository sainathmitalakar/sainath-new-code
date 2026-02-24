import axios from 'axios';
import authService from './authService';

const API_URL = process.env.REACT_APP_API_URL || 'http://localhost:8000/api';

// Create axios instance
const api = axios.create({
  baseURL: API_URL,
  headers: {
    'Content-Type': 'application/json',
  },
});

// Request interceptor to add auth token
api.interceptors.request.use(
  (config) => {
    const token = authService.getToken();
    if (token) {
      config.headers.Authorization = `Bearer ${token}`;
    }
    return config;
  },
  (error) => {
    return Promise.reject(error);
  }
);

// Response interceptor to handle errors
api.interceptors.response.use(
  (response) => response,
  (error) => {
    if (error.response?.status === 401) {
      authService.logout();
      window.location.href = '/login';
    }
    return Promise.reject(error);
  }
);

// Auth endpoints
export const authAPI = {
  login: (username, password) =>
    api.post('/auth/token', new URLSearchParams({ username, password }), {
      headers: { 'Content-Type': 'application/x-www-form-urlencoded' }
    }),
  getCurrentUser: () => api.get('/users/me'),
};

// Patient endpoints
export const patientAPI = {
  getAll: (skip = 0, limit = 100) =>
    api.get('/patients/', { params: { skip, limit } }),
  getById: (id) => api.get(`/patients/${id}`),
  create: (data) => api.post('/patients/', data),
  update: (id, data) => api.put(`/patients/${id}`, data),
  delete: (id) => api.delete(`/patients/${id}`),
};

// Sample endpoints
export const sampleAPI = {
  getAll: (skip = 0, limit = 100) =>
    api.get('/samples/', { params: { skip, limit } }),
  getById: (id) => api.get(`/samples/${id}`),
  getByPatient: (patientId) => api.get(`/samples/patient/${patientId}`),
  create: (data) => api.post('/samples/', data),
  update: (id, data) => api.put(`/samples/${id}`, data),
  delete: (id) => api.delete(`/samples/${id}`),
};

// Test endpoints
export const testAPI = {
  getAll: (skip = 0, limit = 100) =>
    api.get('/tests/', { params: { skip, limit } }),
  getById: (id) => api.get(`/tests/${id}`),
  getBySample: (sampleId) => api.get(`/tests/sample/${sampleId}`),
  create: (data) => api.post('/tests/', data),
  update: (id, data) => api.put(`/tests/${id}`, data),
  delete: (id) => api.delete(`/tests/${id}`),
};

// Report endpoints
export const reportAPI = {
  getAll: (skip = 0, limit = 100) =>
    api.get('/reports/', { params: { skip, limit } }),
  getById: (id) => api.get(`/reports/${id}`),
  getByPatient: (patientId) => api.get(`/reports/patient/${patientId}`),
  create: (data) => api.post('/reports/', data),
  update: (id, data) => api.put(`/reports/${id}`, data),
  delete: (id) => api.delete(`/reports/${id}`),
  approve: (id) => api.post(`/reports/${id}/approve`),
};

// User endpoints
export const userAPI = {
  getAll: (skip = 0, limit = 100) =>
    api.get('/users/', { params: { skip, limit } }),
  getById: (id) => api.get(`/users/${id}`),
  create: (data) => api.post('/users/', data),
  update: (id, data) => api.put(`/users/${id}`, data),
  delete: (id) => api.delete(`/users/${id}`),
};

// Dashboard/Statistics endpoints
export const statsAPI = {
  getDashboard: () => api.get('/stats/dashboard'),
};

export default api;
