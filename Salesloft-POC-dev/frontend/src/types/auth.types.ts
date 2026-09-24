export interface LoginRequest {
  username: string
  password: string
}

export interface SignupRequest {
  username: string
  password: string
  role: string
  facilityId: number
  facilityName: string
  /** Links the new account to an existing staff record so "My Schedule" resolves. */
  staffId?: number
}

export interface FacilityScopeDto {
  facilityId: number
  facilityName: string
}

export interface LoginResponse {
  userId: number
  username: string
  role: string
  facilityScope: FacilityScopeDto | null
  token: string
  expiresAt: string
}

export interface AuthState {
  userId: number
  username: string
  role: string
  facilityScope: FacilityScopeDto | null
  token: string
  expiresAt: string
}