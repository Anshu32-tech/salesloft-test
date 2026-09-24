let lastCorrelationId: string | null = null

export function extractCorrelationId(headers: Headers): string | null {
  const correlationId = headers.get('X-Correlation-ID') || headers.get('x-correlation-id')
  if (correlationId) {
    lastCorrelationId = correlationId
  }
  return correlationId
}

export function extractCorrelationIdFromError(error: any): string | null {
  if (error?.response?.headers) {
    const headers = error.response.headers
    const correlationId = headers['x-correlation-id'] || headers['X-Correlation-ID']
    if (correlationId) {
      lastCorrelationId = correlationId
      return correlationId
    }
  }
  return null
}

export function setLastCorrelationId(correlationId: string) {
  lastCorrelationId = correlationId
}

export function getLastCorrelationId(): string | null {
  return lastCorrelationId
}

export function clearLastCorrelationId() {
  lastCorrelationId = null
}