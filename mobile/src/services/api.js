import axios from 'axios';
import * as SecureStore from 'expo-secure-store';

// Configure EXPO_PUBLIC_API_URL in mobile/.env (see mobile/.env.example)
// Defaults to Android Emulator localhost alias (10.0.2.2) if not set
export const BASE_URL = process.env.EXPO_PUBLIC_API_URL || 'http://10.0.2.2:8080';

const api = axios.create({
  baseURL: BASE_URL,
  headers: {
    'Content-Type': 'application/json',
  },
  timeout: 10000,
});

// Interceptor to automatically attach JWT Token from SecureStore
api.interceptors.request.use(
  async (config) => {
    try {
      const token = await SecureStore.getItemAsync('user_token');
      if (token) {
        config.headers.Authorization = `Bearer ${token}`;
      }
    } catch (e) {
      console.log('Error reading token from SecureStore:', e);
    }
    return config;
  },
  (error) => Promise.reject(error)
);

// Interceptor to handle unauthorized / session expired
api.interceptors.response.use(
  (response) => response,
  async (error) => {
    if (error.response && error.response.status === 401) {
      try {
        await SecureStore.deleteItemAsync('user_token');
      } catch (e) {}
    }
    return Promise.reject(error);
  }
);

export default api;
