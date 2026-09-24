export interface Schedule {
  scheduleId: number
  userId: number
  shiftDate: string
  startTime: string
  endTime: string
  facilityId: number
}

export interface ScheduleListResponse {
  schedules: Schedule[]
}

export interface ShiftDetail {
  shiftId: string
  date: string
  startTime: string
  endTime: string
  role: string
  location: string
  rosterWeekId: string
  publishedAt: string
  additionalDetails?: any
}

export interface ScheduleResponse {
  shifts: ShiftDetail[]
  totalCount: number
  dateRangeStart: string
  dateRangeEnd: string
}