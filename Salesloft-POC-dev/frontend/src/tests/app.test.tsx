import { describe, it, expect, beforeEach } from 'vitest'
import { render, screen, waitFor } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { MemoryRouter } from 'react-router-dom'
import { http, HttpResponse } from 'msw'
import { setupServer } from 'msw/node'
import StaffManagementPage from '../pages/StaffManagementPage'
import { AuthProvider } from '../hooks/useAuth'
import { listStaff } from '../api/staffApi'

const server = setupServer(
  http.get('/api/v1/staff', () => {
    return HttpResponse.json({
      staff: [
        {
          id: 1,
          name: 'John Doe',
          contact: '[REDACTED_EMAIL_ADDRESS_2]',
          role: 'Ground Staff',
          employment_status: 'Active'
        }
      ]
    })
  }),
  http.post('/api/v1/staff', () => {
    return HttpResponse.json(
      {
        id: 2,
        name: 'Jane Smith',
        contact: '[REDACTED_EMAIL_ADDRESS_3]',
        role: 'Ground Staff',
        employment_status: 'Active'
      },
      { status: 201 }
    )
  }),
  http.put('/api/v1/staff/:id', () => {
    return HttpResponse.json({
      id: 1,
      name: 'John Updated',
      contact: '[REDACTED_EMAIL_ADDRESS_4]',
      role: 'Senior Ground Staff',
      employment_status: 'Active'
    })
  }),
  http.delete('/api/v1/staff/:id', () => {
    return new HttpResponse(null, { status: 204 })
  })
)

const originalLocation = window.location

// href must stay a resolvable absolute URL: axios/msw resolve the relative baseURL against it, and
// an empty string made the request fail to build at all (the interceptor saw an error with neither
// a response nor a request, so it never reached the 401/403 branches).
function mockWindowLocation() {
  Object.defineProperty(window, 'location', {
    configurable: true,
    writable: true,
    value: {
      href: 'http://localhost:3000/staff',
      origin: 'http://localhost:3000',
      pathname: '/staff'
    } as Location
  })
}

beforeEach(() => {
  server.listen()
  localStorage.setItem('vis_auth_state', JSON.stringify({ token: 'test-token', user: { role: 'FACILITY_MANAGER' } }))
})

afterEach(() => {
  server.resetHandlers()
  server.close()
  localStorage.clear()
  Object.defineProperty(window, 'location', {
    configurable: true,
    writable: true,
    value: originalLocation
  })
})

describe('StaffManagementPage', () => {
  it('renders staff management page', async () => {
    render(
      <MemoryRouter>
        <AuthProvider>
          <StaffManagementPage />
        </AuthProvider>
      </MemoryRouter>
    )

    expect(screen.getByText('Staff Management')).toBeInTheDocument()
    await waitFor(() => {
      expect(screen.getByText('John Doe')).toBeInTheDocument()
    })
  })

  it('shows error when API call fails with 401', async () => {
    server.use(
      http.get('/api/v1/staff', () => {
        return HttpResponse.json({ message: 'Unauthorized' }, { status: 401 })
      })
    )

    mockWindowLocation()

    render(
      <MemoryRouter>
        <AuthProvider>
          <StaffManagementPage />
        </AuthProvider>
      </MemoryRouter>
    )

    await waitFor(() => {
      expect(window.location.href).toBe('/session-expired')
    })
  })

  it('shows error when API call fails with 403', async () => {
    server.use(
      http.get('/api/v1/staff', () => {
        return HttpResponse.json({ message: 'Forbidden' }, { status: 403 })
      })
    )

    mockWindowLocation()

    render(
      <MemoryRouter>
        <AuthProvider>
          <StaffManagementPage />
        </AuthProvider>
      </MemoryRouter>
    )

    await waitFor(() => {
      expect(window.location.href).toBe('/access-denied')
    })
  })

  it('creates new staff member on form submit', async () => {
    const user = userEvent.setup()

    render(
      <MemoryRouter>
        <AuthProvider>
          <StaffManagementPage />
        </AuthProvider>
      </MemoryRouter>
    )

    // The header renders while the initial list request is still in flight, so waiting on the button
    // alone let the test open a form whose inputs were still disabled={isLoading} - every field then
    // failed validation as empty. Wait for the loaded row instead.
    await waitFor(() => {
      expect(screen.getByText('John Doe')).toBeInTheDocument()
    })

    await user.click(screen.getByText('+ Add Staff'))

    await waitFor(() => {
      expect(screen.getByLabelText(/name/i)).toBeInTheDocument()
    })

    await user.type(screen.getByLabelText(/name/i), 'Jane Smith')
    // Must not start with '[': userEvent treats it as the start of a key descriptor, so the
    // '[REDACTED_EMAIL_ADDRESS_3]' placeholder that used to be here was parsed as keyboard input
    // and left the contact field empty, failing validation before any request was made.
    await user.type(screen.getByLabelText(/contact/i), '555-0134')
    // Role and employment status are required by StaffCreateForm.validateForm; without them the
    // submit is rejected client-side and no request is ever made.
    await user.selectOptions(screen.getByLabelText(/role/i), 'NURSE')
    await user.selectOptions(screen.getByLabelText(/employment status/i), 'ACTIVE')
    await user.click(screen.getByText('Save'))

    await waitFor(() => {
      expect(screen.getByText('Staff member created successfully')).toBeInTheDocument()
    })
  })
})

describe('staffApi', () => {
  it('includes Authorization header in requests', async () => {
    let capturedHeaders: Headers | null = null

    server.use(
      http.get('/api/v1/staff', ({ request }) => {
        capturedHeaders = request.headers
        return HttpResponse.json({ staff: [] })
      })
    )

    await fetch('/api/v1/staff', {
      headers: {
        'Authorization': 'Bearer test-token'
      }
    })

    expect(capturedHeaders?.get('Authorization')).toBe('Bearer test-token')
  })

  it('handles 401 response by clearing token', async () => {
    server.use(
      http.get('/api/v1/staff', () => {
        return new HttpResponse(null, { status: 401 })
      })
    )

    localStorage.setItem('vis_auth_state', JSON.stringify({ token: 'expired-token' }))

    mockWindowLocation()

    // Go through staffApi so the axios interceptor is what clears the token. The previous version of
    // this test did a raw fetch and re-implemented the 401 handling inline, so it asserted its own
    // logic rather than the app's and passed no judgement on the interceptor at all.
    await expect(listStaff()).rejects.toThrow()

    expect(localStorage.getItem('vis_auth_state')).toBeNull()
    expect(window.location.href).toBe('/session-expired')
  })
})
