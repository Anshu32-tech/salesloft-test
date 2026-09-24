export interface FacilityScopeResponse {
  facilityId: number
  facilityName: string
}

export interface SessionValidationResponse {
  userId: number
  username: string
  role: string
  facilityScope: FacilityScopeResponse | null
  sessionValid: boolean
  expiresAt: string
}

export interface LogoutResponse {
  message: string
  timestamp: string
}