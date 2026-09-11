import axios from 'axios';
import AsyncStorage from '@react-native-async-storage/async-storage';

export const API_BASE_URL = 'https://banking-system-pt28.onrender.com';
const api = axios.create({ baseURL: `${API_BASE_URL}/api`, headers: { 'Content-Type': 'application/json' } });
const transactionsApi = axios.create({ baseURL: `${API_BASE_URL}/transactions`, headers: { 'Content-Type': 'application/json' } });

let unauthorizedHandler = null;
export const setUnauthorizedHandler = (handler) => { unauthorizedHandler = handler; };

const attachToken = async (config) => {
  const token = await AsyncStorage.getItem('token');
  if (token) config.headers.Authorization = `Bearer ${token}`;
  return config;
};
api.interceptors.request.use(attachToken);
transactionsApi.interceptors.request.use(attachToken);
const handleError = async (error) => {
  if (error.response?.status === 401 && !error.config?.url?.includes('/auth/')) {
    await AsyncStorage.multiRemove(['token', 'userId', 'role']);
    unauthorizedHandler?.();
  }
  return Promise.reject(error);
};
api.interceptors.response.use((response) => response, handleError);
transactionsApi.interceptors.response.use((response) => response, handleError);

export const authApi = {
  login: (data) => api.post('/auth/login', data),
  register: (data) => api.post('/auth/register', data),
};
export const accountApi = {
  getByUser: (userId) => api.get(`/accounts/user/${userId}`),
  create: (userId, accountType) => api.post(`/accounts?userId=${encodeURIComponent(userId)}`, { accountType }),
  balance: (accountId) => api.get(`/accounts/${accountId}/balance`),
  deposit: (accountId, amount) => api.post(`/accounts/${accountId}/deposit`, { amount, accountId }),
  withdraw: (accountId, amount) => api.post(`/accounts/${accountId}/withdraw`, { amount, accountId }),
  transfer: (fromAccountId, toAccountId, amount) => api.post('/accounts/transfer', { fromAccountId, toAccountId, amount }),
};
export const transactionApi = {
  list: (accountId) => transactionsApi.get(`/account/${accountId}`),
  analytics: (accountId) => transactionsApi.get(`/analytics/${accountId}`),
};
export const userApi = { get: (userId) => api.get(`/users/${userId}`) };

export default api;