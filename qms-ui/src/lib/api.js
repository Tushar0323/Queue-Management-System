import axios from 'axios'
import { selectAuth, logout } from '../store/slices/authSlice'
import { store } from '../store/store'

const API_BASE_URL = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8081'

export const api = axios.create({
  baseURL: API_BASE_URL,
  timeout: 15000,
})

function getAccessToken() {
  return selectAuth(store.getState())?.accessToken || null
}

// Request interceptor: Add authorization header
api.interceptors.request.use((config) => {
  const token = getAccessToken()
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

// Response interceptor: Handle 401 Unauthorized (token expired/invalid)
api.interceptors.response.use(
  (response) => response,
  (error) => {
    if (error.response?.status === 401) {
      // Token expired or invalid - clear auth and redirect to login
      console.warn('Unauthorized: Token expired or invalid')
      store.dispatch(logout())
      
      // Optionally redirect to login page if this is a client-side render
      if (typeof window !== 'undefined') {
        window.location.href = '/login'
      }
    }
    return Promise.reject(error)
  }
)

export const endpoints = {
  sendOtp: '/api/v1/auth/send-otp',
  verifyOtp: '/api/v1/auth/verify-otp',
  centers: '/api/v1/catalog/centers',
  servicesByCenter: (centerId) => `/api/v1/catalog/centers/${centerId}/services`,
  queueBook: '/api/v1/queue/token',
  myTickets: (days = 2, limit = 5) => `/api/v1/queue/my-tickets?days=${days}&limit=${limit}`,
  queueStatus: (entryId) => `/api/v1/queue/status/${entryId}`,
  queueEstimate: (queueKey) => `/api/v1/queue/${encodeURIComponent(queueKey)}/estimate`,
  adminCenters: '/api/v1/admin/centers',
  adminServices: '/api/v1/admin/services',
  adminSlots: '/api/v1/admin/slots',
  adminCreateUser: '/api/v1/admin/users/admin',
  adminCenterQueue: (centerId, date) => `/api/v1/admin/centers/${centerId}/queue${date ? `?date=${date}` : ''}`,
  adminNext: '/api/v1/admin/queue/next',
  adminPause: '/api/v1/admin/queue/pause',
  adminResume: '/api/v1/admin/queue/resume',
  adminComplete: (queueEntryId) => `/api/v1/admin/queue/${queueEntryId}/complete`,
}

export { API_BASE_URL }
