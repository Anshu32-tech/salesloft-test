import { createContext, useContext, useState, useEffect, ReactNode } from 'react'
import type { LoginResponse, AuthState } from '../types/auth.types'
import { validateSession as validateSessionApi } from '../api/sessionApi'

interface AuthContextType {
  isAuthenticated: boolean
  user: AuthState | null
  setAuthState: (response: LoginResponse) => void
  logout: () => void
  validateSession: () => Promise<void>
}

const AuthContext = createContext<AuthContextType | undefined>(undefined)

const AUTH_STORAGE_KEY = 'vis_auth_state'

export function AuthProvider({ children }: { children: ReactNode }) {
  const [authState, setAuthStateInternal] = useState<AuthState | null>(() => {
    const stored = localStorage.getItem(AUTH_STORAGE_KEY)
    if (stored) {
      try {
        const parsed = JSON.parse(stored)
        const expiresAt = new Date(parsed.expiresAt)
        if (expiresAt > new Date()) {
          return parsed
        } else {
          localStorage.removeItem(AUTH_STORAGE_KEY)
        }
      } catch {
        localStorage.removeItem(AUTH_STORAGE_KEY)
      }
    }
    return null
  })

  const setAuthState = (response: LoginResponse) => {
    const state: AuthState = {
      userId: response.userId,
      username: response.username,
      role: response.role,
      facilityScope: response.facilityScope,
      token: response.token,
      expiresAt: response.expiresAt
    }
    setAuthStateInternal(state)
    localStorage.setItem(AUTH_STORAGE_KEY, JSON.stringify(state))
  }

  const logout = () => {
    setAuthStateInternal(null)
    localStorage.removeItem(AUTH_STORAGE_KEY)
  }

  const validateSession = async () => {
    if (!authState) {
      return
    }

    try {
      const response = await validateSessionApi()
      if (response.sessionValid) {
        setAuthState({
          userId: response.userId,
          username: response.username,
          role: response.role,
          facilityScope: response.facilityScope,
          token: authState.token,
          expiresAt: response.expiresAt
        })
      } else {
        logout()
      }
    } catch (error) {
      logout()
    }
  }

  useEffect(() => {
    if (authState) {
      const expiresAt = new Date(authState.expiresAt)
      const now = new Date()
      if (expiresAt <= now) {
        logout()
      }
    }
  }, [authState])

  return (
    <AuthContext.Provider
      value={{
        isAuthenticated: !!authState,
        user: authState,
        setAuthState,
        logout,
        validateSession
      }}
    >
      {children}
    </AuthContext.Provider>
  )
}

export function useAuth() {
  const context = useContext(AuthContext)
  if (context === undefined) {
    throw new Error('useAuth must be used within an AuthProvider')
  }
  return context
}