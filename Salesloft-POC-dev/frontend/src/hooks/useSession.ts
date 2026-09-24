import { useState, useEffect } from 'react'
import { validateSession as validateSessionApi } from '../api/sessionApi'
import type { SessionValidationResponse } from '../types/session.types'

interface UseSessionResult {
  isLoading: boolean
  isValid: boolean
  userContext: SessionValidationResponse | null
  error: string | null
  revalidate: () => Promise<void>
}

export function useSession(): UseSessionResult {
  const [isLoading, setIsLoading] = useState(true)
  const [isValid, setIsValid] = useState(false)
  const [userContext, setUserContext] = useState<SessionValidationResponse | null>(null)
  const [error, setError] = useState<string | null>(null)

  const validate = async () => {
    setIsLoading(true)
    setError(null)
    
    try {
      const response = await validateSessionApi()
      setIsValid(response.sessionValid)
      setUserContext(response)
    } catch (err) {
      setIsValid(false)
      setUserContext(null)
      setError(err instanceof Error ? err.message : 'Session validation failed')
    } finally {
      setIsLoading(false)
    }
  }

  useEffect(() => {
    validate()
  }, [])

  return {
    isLoading,
    isValid,
    userContext,
    error,
    revalidate: validate
  }
}