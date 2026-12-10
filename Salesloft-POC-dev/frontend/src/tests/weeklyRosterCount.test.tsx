import { fireEvent, render, screen } from '@testing-library/react'
import { beforeEach, describe, expect, it, vi } from 'vitest'
import WeeklyRosterPage from '../pages/WeeklyRosterPage'
import { getRosterByWeek } from '../api/rosterApi'
import type { RosterResponse } from '../types/roster.types'

vi.mock('../hooks/useAuth', () => {
  const user = { facilityScope: { facilityId: 100 } }
  return { useAuth: () => ({ user }) }
})
vi.mock('../api/rosterApi', () => ({ getRosterByWeek: vi.fn() }))
vi.mock('../components/ComplianceReviewPanel', () => ({ default: () => null }))

const otherWeek = '2029-W01'
const emptyWeek = '2029-W02'
const missingWeek = '2029-W03'

function rosterFor(weekIdentifier: string, count: number): RosterResponse {
  return {
    weekIdentifier,
    rosterId: 1,
    facilityId: 100,
    status: 'DRAFT',
    version: 1,
    assignments: Array.from({ length: count }, (_, index) => ({
      assignmentId: index + 1,
      staffId: index + 1,
      shiftTemplateId: 1,
      dayOfWeek: 'MONDAY',
      startTime: '06:00',
      endTime: '14:00'
    })),
    createdAt: '',
    updatedAt: '',
    lastModifiedBy: 1
  }
}

describe('weekly roster assignment count', () => {
  beforeEach(() => {
    vi.mocked(getRosterByWeek).mockImplementation(async week => {
      if (week === missingWeek) throw new Error('No roster found for week ' + week)
      return rosterFor(week, week === emptyWeek ? 0 : week === otherWeek ? 1 : 2)
    })
  })

  it('displays the count for the selected week and updates it when that week changes', async () => {
    render(<WeeklyRosterPage />)
    expect(await screen.findByText('Shift assignments: 2')).toBeInTheDocument()

    fireEvent.change(screen.getByLabelText('Select week'), { target: { value: otherWeek } })

    expect(await screen.findByText('Shift assignments: 1')).toBeInTheDocument()
    expect(screen.queryByText('Shift assignments: 2')).not.toBeInTheDocument()
  })

  it('shows zero for an empty roster and a week with no roster', async () => {
    render(<WeeklyRosterPage />)
    await screen.findByText('Shift assignments: 2')
    const selector = screen.getByLabelText('Select week')

    fireEvent.change(selector, { target: { value: emptyWeek } })
    expect(await screen.findByText('Shift assignments: 0')).toBeInTheDocument()

    fireEvent.change(selector, { target: { value: missingWeek } })
    expect(await screen.findByText('No Roster Found')).toBeInTheDocument()
    expect(screen.getByText('Shift assignments: 0')).toBeInTheDocument()
  })
})
