import apiClient from './authApi'

export interface ExportError {
  status: number
  message: string
}

export async function exportRosterToCsv(rosterId: number): Promise<void> {
  try {
    // responseType must be passed as the request config (third argument); passing it as
    // the request body silently leaves the CSV to be parsed as text instead of a blob.
    const response = await apiClient.post(
      `/rosters/${rosterId}/export`,
      {},
      {
        responseType: 'blob'
      }
    )

    const contentDisposition = response.headers['content-disposition']
    let filename = `roster_${rosterId}_${new Date().toISOString().split('T')[0]}.csv`
    
    if (contentDisposition) {
      const filenameMatch = contentDisposition.match(/filename="?(.+)"?/i)
      if (filenameMatch && filenameMatch[1]) {
        filename = filenameMatch[1].replace(/"/g, '')
      }
    }

    const blob = new Blob([response.data], { type: 'text/csv' })
    const url = window.URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url
    link.download = filename
    link.style.display = 'none'
    document.body.appendChild(link)
    link.click()
    document.body.removeChild(link)
    window.URL.revokeObjectURL(url)
  } catch (error: any) {
    if (error.response) {
      const status = error.response.status
      let message = 'Failed to export roster'

      if (status === 409) {
        message = 'Roster is not finalized'
      } else if (status === 403) {
        message = 'You are not authorized to export this roster'
      } else if (status === 404) {
        message = 'Roster not found'
      } else if (status === 500) {
        message = 'CSV generation failed'
      } else if (error.response.data) {
        try {
          const text = await error.response.data.text()
          const parsed = JSON.parse(text)
          message = parsed.message || message
        } catch {
          message = error.response.data.message || message
        }
      }

      const exportError: ExportError = {
        status,
        message
      }
      throw exportError
    } else if (error.request) {
      throw {
        status: 0,
        message: 'Network error. Please check your connection.'
      } as ExportError
    } else {
      throw {
        status: 0,
        message: error.message || 'An unexpected error occurred'
      } as ExportError
    }
  }
}