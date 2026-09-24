# hooks-use

## Overview

Directory-based community: frontend/src/hooks

- **Size**: 20 nodes
- **Cohesion**: 0.0404
- **Dominant Language**: typescript

## Members

| Name | Kind | File | Lines |
|------|------|------|-------|
| AuthProvider | Function | E:\AAVA\testing\Salesloft-POC\frontend\src\hooks\useAuth.tsx | 17-101 |
| setAuthState | Function | E:\AAVA\testing\Salesloft-POC\frontend\src\hooks\useAuth.tsx | 36-47 |
| logout | Function | E:\AAVA\testing\Salesloft-POC\frontend\src\hooks\useAuth.tsx | 49-52 |
| validateSession | Function | E:\AAVA\testing\Salesloft-POC\frontend\src\hooks\useAuth.tsx | 54-76 |
| useAuth | Function | E:\AAVA\testing\Salesloft-POC\frontend\src\hooks\useAuth.tsx | 103-109 |
| useHolidays | Function | E:\AAVA\testing\Salesloft-POC\frontend\src\hooks\useHolidays.ts | 19-61 |
| useManagerRequestReview | Function | E:\AAVA\testing\Salesloft-POC\frontend\src\hooks\useManagerRequestReview.ts | 16-86 |
| useSession | Function | E:\AAVA\testing\Salesloft-POC\frontend\src\hooks\useSession.ts | 13-47 |
| validate | Function | E:\AAVA\testing\Salesloft-POC\frontend\src\hooks\useSession.ts | 19-34 |
| useShifts | Function | E:\AAVA\testing\Salesloft-POC\frontend\src\hooks\useShifts.ts | 17-69 |
| useStaff | Function | E:\AAVA\testing\Salesloft-POC\frontend\src\hooks\useStaff.ts | 17-129 |
| useTelemetry | Function | E:\AAVA\testing\Salesloft-POC\frontend\src\hooks\useTelemetry.ts | 19-38 |
| trackPageLoad | Function | E:\AAVA\testing\Salesloft-POC\frontend\src\hooks\useTelemetry.ts | 40-59 |
| trackActionSuccess | Function | E:\AAVA\testing\Salesloft-POC\frontend\src\hooks\useTelemetry.ts | 61-81 |
| trackActionFailure | Function | E:\AAVA\testing\Salesloft-POC\frontend\src\hooks\useTelemetry.ts | 83-105 |
| trackUIError | Function | E:\AAVA\testing\Salesloft-POC\frontend\src\hooks\useTelemetry.ts | 107-127 |
| sanitizeErrorMessage | Function | E:\AAVA\testing\Salesloft-POC\frontend\src\hooks\useTelemetry.ts | 129-148 |
| pattern | Function | E:\AAVA\testing\Salesloft-POC\frontend\src\hooks\useTelemetry.ts | 143-145 |
| getTelemetryEvents | Function | E:\AAVA\testing\Salesloft-POC\frontend\src\hooks\useTelemetry.ts | 150-152 |

## Execution Flows

- **handleSubmit** (criticality: 0.80, depth: 2)
- **handleSubmit** (criticality: 0.80, depth: 2)
- **App** (criticality: 0.77, depth: 5)
- **handleWeekChange** (criticality: 0.65, depth: 4)
- **validateSession** (criticality: 0.61, depth: 1)
- **useSession** (criticality: 0.61, depth: 1)
- **handleDeleteConfirm** (criticality: 0.58, depth: 3)
- **handleFormSubmit** (criticality: 0.57, depth: 3)
- **handleLogout** (criticality: 0.56, depth: 1)
- **listShifts** (criticality: 0.51, depth: 2)
- *... and 2 more flows.*

## Dependencies

### Outgoing

- `useState` (24 edge(s))
- `setError` (21 edge(s))
- `useCallback` (14 edge(s))
- `setIsLoading` (14 edge(s))
- `useEffect` (6 edge(s))
- `includes` (5 edge(s))
- `navigate` (5 edge(s))
- `toISOString` (4 edge(s))
- `push` (4 edge(s))
- `slice` (4 edge(s))
- `removeItem` (3 edge(s))
- `setSelectedRequest` (3 edge(s))
- `refreshStaffList` (3 edge(s))
- `setAuthStateInternal` (2 edge(s))
- `E:\AAVA\testing\Salesloft-POC\frontend\src\api\sessionApi.ts::validateSessionApi` (2 edge(s))

### Incoming

- `E:\AAVA\testing\Salesloft-POC\frontend\src\hooks\useTelemetry.ts` (8 edge(s))
- `E:\AAVA\testing\Salesloft-POC\frontend\src\hooks\useAuth.tsx` (5 edge(s))
- `E:\AAVA\testing\Salesloft-POC\frontend\src\api\authApi.ts` (3 edge(s))
- `E:\AAVA\testing\Salesloft-POC\frontend\src\pages\SessionExpiredPage.tsx::SessionExpiredPage` (2 edge(s))
- `E:\AAVA\testing\Salesloft-POC\frontend\src\App.tsx::App` (2 edge(s))
- `E:\AAVA\testing\Salesloft-POC\frontend\src\pages\ManagerRequestReviewPage.tsx::ManagerRequestReviewPage` (2 edge(s))
- `E:\AAVA\testing\Salesloft-POC\frontend\src\pages\ShiftManagementPage.tsx::ShiftManagementPage` (2 edge(s))
- `E:\AAVA\testing\Salesloft-POC\frontend\src\hooks\useSession.ts` (2 edge(s))
- `E:\AAVA\testing\Salesloft-POC\frontend\src\api\rosterApi.ts::getRosterByWeek` (2 edge(s))
- `E:\AAVA\testing\Salesloft-POC\frontend\src\api\rosterApi.ts::saveDraftRoster` (2 edge(s))
- `E:\AAVA\testing\Salesloft-POC\frontend\src\api\rosterApi.ts::getRosterStatus` (2 edge(s))
- `E:\AAVA\testing\Salesloft-POC\frontend\src\api\rosterApi.ts::publishRoster` (2 edge(s))
- `E:\AAVA\testing\Salesloft-POC\frontend\src\api\shiftApi.ts::createShift` (2 edge(s))
- `E:\AAVA\testing\Salesloft-POC\frontend\src\api\shiftApi.ts::updateShift` (2 edge(s))
- `E:\AAVA\testing\Salesloft-POC\frontend\src\api\shiftApi.ts::deleteShift` (2 edge(s))
