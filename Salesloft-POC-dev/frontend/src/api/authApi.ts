import axios from 'axios'
import type { LoginRequest, LoginResponse, SignupRequest } from '../types/auth.types'
import { extractCorrelationId, setLastCorrelationId } from '../utils/correlationId'
import { trackActionSuccess, trackActionFailure } from '../hooks/useTelemetry'

const apiClient = axios.create({
  baseURL: '/api/v1',
  headers: {
    'Content-Type': 'application/json'
  },
  timeout: 10000
})

apiClient.interceptors.request.use(
  (config) => {
    const correlationId = crypto.randomUUID()
    config.headers['X-Correlation-ID'] = correlationId
    setLastCorrelationId(correlationId)

    const authStateStr = localStorage.getItem('vis_auth_state')
    if (authStateStr) {
      try {
        const authState = JSON.parse(authStateStr)
        if (authState && authState.token) {
          config.headers['Authorization'] = `Bearer ${authState.token}`
        }
      } catch (e) {
        // ignore parse error
      }
    }
    
    return config
  },
  (error) => {
    return Promise.reject(error)
  }
)

apiClient.interceptors.response.use(
  (response) => {
    const correlationId = response.headers['x-correlation-id'] || response.headers['X-Correlation-ID']
    if (correlationId) {
      setLastCorrelationId(correlationId)
    }
    return response
  },
  (error) => {
    let correlationId: string | null = null
    
    if (error.response) {
      correlationId = error.response.headers['x-correlation-id'] || error.response.headers['X-Correlation-ID']
      if (correlationId) {
        setLastCorrelationId(correlationId)
      }
      
      if (error.response.status === 401) {
        const currentPath = window.location.pathname
        if (currentPath !== '/login' && currentPath !== '/session-expired') {
          localStorage.removeItem('vis_auth_state')
          window.location.href = '/session-expired'
        }
      } else if (error.response.status === 403) {
        // The session is still valid, the role just isn't sufficient - keep the token and send the
        // user to /access-denied rather than logging them out.
        const currentPath = window.location.pathname
        if (currentPath !== '/access-denied') {
          window.location.href = '/access-denied'
        }
      }
      const backendMessage = error.response.data?.message || 'An error occurred'
      const errorMessage = `HTTP ${error.response.status}: ${backendMessage}`
      trackActionFailure(error.config?.url || 'unknown', errorMessage, correlationId || undefined)
      throw new Error(errorMessage)
    } else if (error.request) {
      trackActionFailure(error.config?.url || 'unknown', 'Network error', correlationId || undefined)
      throw new Error('Network error. Please check your connection.')
    } else {
      trackActionFailure('unknown', 'Unexpected error', correlationId || undefined)
      throw new Error('An unexpected error occurred')
    }
  }
)

export async function login(credentials: LoginRequest): Promise<LoginResponse> {
  const response = await apiClient.post<LoginResponse>('/auth/login', credentials)
  const correlationId = response.headers['x-correlation-id'] || response.headers['X-Correlation-ID']
  trackActionSuccess('login', correlationId)
  return response.data
}

export async function signup(request: SignupRequest): Promise<LoginResponse> {
  const response = await apiClient.post<LoginResponse>('/auth/signup', request)
  const correlationId = response.headers['x-correlation-id'] || response.headers['X-Correlation-ID']
  trackActionSuccess('signup', correlationId)
  return response.data
}

export default apiClient