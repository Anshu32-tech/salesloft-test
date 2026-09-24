export interface ExportError {
  status: number
  message: string
}

export type ExportStatus = 'idle' | 'loading' | 'success' | 'error'

export interface ExportState {
  status: ExportStatus
  error: ExportError | null
}