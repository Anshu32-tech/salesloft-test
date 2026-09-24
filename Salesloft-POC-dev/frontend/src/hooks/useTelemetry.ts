import { useEffect, useRef } from 'react'

interface TelemetryEvent {
  eventType: 'page_load' | 'action_success' | 'action_failure' | 'ui_error'
  timestamp: string
  duration?: number
  actionName?: string
  errorMessage?: string
  correlationId?: string
  url?: string
}

interface UseTelemetryOptions {
  trackPageLoad?: boolean
}

let telemetryEvents: TelemetryEvent[] = []

export function useTelemetry(options: UseTelemetryOptions = { trackPageLoad: true }) {
  const pageLoadTimeRef = useRef<number>(Date.now())
  const hasTrackedPageLoad = useRef<boolean>(false)

  useEffect(() => {
    if (options.trackPageLoad && !hasTrackedPageLoad.current) {
      const loadTime = Date.now() - pageLoadTimeRef.current
      
      trackPageLoad(loadTime)
      hasTrackedPageLoad.current = true
    }
  }, [options.trackPageLoad])

  return {
    trackActionSuccess,
    trackActionFailure,
    trackUIError,
    getTelemetryEvents
  }
}

function trackPageLoad(duration: number) {
  const event: TelemetryEvent = {
    eventType: 'page_load',
    timestamp: new Date().toISOString(),
    duration,
    url: window.location.pathname
  }

  telemetryEvents.push(event)

  console.info('Telemetry: Page Load', {
    duration: `${duration}ms`,
    url: event.url,
    timestamp: event.timestamp
  })

  if (telemetryEvents.length > 100) {
    telemetryEvents = telemetryEvents.slice(-50)
  }
}

export function trackActionSuccess(actionName: string, correlationId?: string) {
  const event: TelemetryEvent = {
    eventType: 'action_success',
    timestamp: new Date().toISOString(),
    actionName,
    correlationId,
    url: window.location.pathname
  }

  telemetryEvents.push(event)

  console.info('Telemetry: Action Success', {
    action: actionName,
    correlationId: correlationId || 'N/A',
    timestamp: event.timestamp
  })

  if (telemetryEvents.length > 100) {
    telemetryEvents = telemetryEvents.slice(-50)
  }
}

export function trackActionFailure(actionName: string, errorMessage: string, correlationId?: string) {
  const event: TelemetryEvent = {
    eventType: 'action_failure',
    timestamp: new Date().toISOString(),
    actionName,
    errorMessage: sanitizeErrorMessage(errorMessage),
    correlationId,
    url: window.location.pathname
  }

  telemetryEvents.push(event)

  console.error('Telemetry: Action Failure', {
    action: actionName,
    error: event.errorMessage,
    correlationId: correlationId || 'N/A',
    timestamp: event.timestamp
  })

  if (telemetryEvents.length > 100) {
    telemetryEvents = telemetryEvents.slice(-50)
  }
}

export function trackUIError(errorMessage: string, correlationId?: string) {
  const event: TelemetryEvent = {
    eventType: 'ui_error',
    timestamp: new Date().toISOString(),
    errorMessage: sanitizeErrorMessage(errorMessage),
    correlationId,
    url: window.location.pathname
  }

  telemetryEvents.push(event)

  console.error('Telemetry: UI Error', {
    error: event.errorMessage,
    correlationId: correlationId || 'N/A',
    timestamp: event.timestamp
  })

  if (telemetryEvents.length > 100) {
    telemetryEvents = telemetryEvents.slice(-50)
  }
}

function sanitizeErrorMessage(message: string): string {
  const sensitivePatterns = [
    /password[:\s=]+[^\s,}]+/gi,
    /token[:\s=]+[^\s,}]+/gi,
    /secret[:\s=]+[^\s,}]+/gi,
    /api[_-]?key[:\s=]+[^\s,}]+/gi,
    /authorization[:\s=]+[^\s,}]+/gi,
    /ssn[:\s=]+[^\s,}]+/gi,
    /credit[_-]?card[:\s=]+[^\s,}]+/gi,
    /\b\d{3}-\d{2}-\d{4}\b/g,
    /\b\d{4}[- ]?\d{4}[- ]?\d{4}[- ]?\d{4}\b/g
  ]

  let sanitized = message
  sensitivePatterns.forEach(pattern => {
    sanitized = sanitized.replace(pattern, '[REDACTED]')
  })

  return sanitized
}

export function getTelemetryEvents(): TelemetryEvent[] {
  return [...telemetryEvents]
}