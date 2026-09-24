import apiClient from './authApi'
import type { SessionValidationResponse, LogoutResponse } from '../types/session.types'

export async function validateSession(): Promise<SessionValidationResponse> {
  const response = await apiClient.get<SessionValidationResponse>('/auth/me')

  return response.data
}

export async function logout(): Promise<LogoutResponse> {
  const response = await apiClient.post<LogoutResponse>('/auth/logout')

  return response.data
}
