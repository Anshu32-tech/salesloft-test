# hooks-staff

## Overview

Directory-based community: frontend/src/hooks

- **Size**: 15 nodes
- **Cohesion**: 0.0559
- **Dominant Language**: typescript

## Members

| Name | Kind | File | Lines |
|------|------|------|-------|
| AuthProvider | Function | C:\Users\abhinav.pandey.ASCENDION\Salesloft-POC\frontend\src\hooks\useAuth.tsx | 17-101 |
| setAuthState | Function | C:\Users\abhinav.pandey.ASCENDION\Salesloft-POC\frontend\src\hooks\useAuth.tsx | 36-47 |
| logout | Function | C:\Users\abhinav.pandey.ASCENDION\Salesloft-POC\frontend\src\hooks\useAuth.tsx | 49-52 |
| validateSession | Function | C:\Users\abhinav.pandey.ASCENDION\Salesloft-POC\frontend\src\hooks\useAuth.tsx | 54-76 |
| useAuth | Function | C:\Users\abhinav.pandey.ASCENDION\Salesloft-POC\frontend\src\hooks\useAuth.tsx | 103-109 |
| useRoster | Function | C:\Users\abhinav.pandey.ASCENDION\Salesloft-POC\frontend\src\hooks\useRoster.ts | 31-131 |
| useSession | Function | C:\Users\abhinav.pandey.ASCENDION\Salesloft-POC\frontend\src\hooks\useSession.ts | 13-47 |
| validate | Function | C:\Users\abhinav.pandey.ASCENDION\Salesloft-POC\frontend\src\hooks\useSession.ts | 19-34 |
| useShifts | Function | C:\Users\abhinav.pandey.ASCENDION\Salesloft-POC\frontend\src\hooks\useShifts.ts | 17-69 |
| useStaff | Function | C:\Users\abhinav.pandey.ASCENDION\Salesloft-POC\frontend\src\hooks\useStaff.ts | 17-129 |
| listStaff | Function | C:\Users\abhinav.pandey.ASCENDION\Salesloft-POC\frontend\src\hooks\useStaff.ts | 23-42 |
| createStaff | Function | C:\Users\abhinav.pandey.ASCENDION\Salesloft-POC\frontend\src\hooks\useStaff.ts | 44-64 |
| updateStaff | Function | C:\Users\abhinav.pandey.ASCENDION\Salesloft-POC\frontend\src\hooks\useStaff.ts | 66-86 |
| deactivateStaff | Function | C:\Users\abhinav.pandey.ASCENDION\Salesloft-POC\frontend\src\hooks\useStaff.ts | 88-109 |
| refreshStaffList | Function | C:\Users\abhinav.pandey.ASCENDION\Salesloft-POC\frontend\src\hooks\useStaff.ts | 111-113 |

## Execution Flows

- **App** (criticality: 0.77, depth: 5)
- **handleSubmit** (criticality: 0.76, depth: 1)
- **AuthProvider** (criticality: 0.61, depth: 1)
- **validateSession** (criticality: 0.61, depth: 1)
- **useSession** (criticality: 0.61, depth: 1)
- **handleLogout** (criticality: 0.56, depth: 1)
- **handleCreateStaff** (criticality: 0.46, depth: 3)
- **handleEditSubmit** (criticality: 0.46, depth: 3)
- **handleDeactivateConfirm** (criticality: 0.46, depth: 3)
- **handleSearch** (criticality: 0.43, depth: 1)
- *... and 1 more flows.*

## Dependencies

### Outgoing

- `setError` (26 edge(s))
- `useState` (20 edge(s))
- `setIsLoading` (14 edge(s))
- `useCallback` (8 edge(s))
- `includes` (6 edge(s))
- `setRoster` (5 edge(s))
- `navigate` (5 edge(s))
- `removeItem` (3 edge(s))
- `useEffect` (3 edge(s))
- `setAuthStateInternal` (2 edge(s))
- `C:\Users\abhinav.pandey.ASCENDION\Salesloft-POC\frontend\src\api\sessionApi.ts::validateSessionApi` (2 edge(s))
- `setHasUnsavedChanges` (2 edge(s))
- `setIsSaving` (2 edge(s))
- `setIsPublishing` (2 edge(s))
- `setIsValid` (2 edge(s))

### Incoming

- `C:\Users\abhinav.pandey.ASCENDION\Salesloft-POC\frontend\src\hooks\useStaff.ts` (6 edge(s))
- `C:\Users\abhinav.pandey.ASCENDION\Salesloft-POC\frontend\src\hooks\useAuth.tsx` (5 edge(s))
- `C:\Users\abhinav.pandey.ASCENDION\Salesloft-POC\frontend\src\pages\SessionExpiredPage.tsx::SessionExpiredPage` (2 edge(s))
- `C:\Users\abhinav.pandey.ASCENDION\Salesloft-POC\frontend\src\pages\ShiftManagementPage.tsx::ShiftManagementPage` (2 edge(s))
- `C:\Users\abhinav.pandey.ASCENDION\Salesloft-POC\frontend\src\pages\WeeklyRosterPage.tsx::WeeklyRosterPage` (2 edge(s))
- `C:\Users\abhinav.pandey.ASCENDION\Salesloft-POC\frontend\src\hooks\useSession.ts` (2 edge(s))
- `C:\Users\abhinav.pandey.ASCENDION\Salesloft-POC\frontend\src\main.tsx` (1 edge(s))
- `C:\Users\abhinav.pandey.ASCENDION\Salesloft-POC\frontend\src\components\AppShell.tsx::handleLogout` (1 edge(s))
- `C:\Users\abhinav.pandey.ASCENDION\Salesloft-POC\frontend\src\components\AuthGuard.tsx::validate` (1 edge(s))
- `C:\Users\abhinav.pandey.ASCENDION\Salesloft-POC\frontend\src\pages\LoginPage.tsx::handleSubmit` (1 edge(s))
- `C:\Users\abhinav.pandey.ASCENDION\Salesloft-POC\frontend\src\App.tsx::App` (1 edge(s))
- `C:\Users\abhinav.pandey.ASCENDION\Salesloft-POC\frontend\src\components\AppShell.tsx::AppShell` (1 edge(s))
- `C:\Users\abhinav.pandey.ASCENDION\Salesloft-POC\frontend\src\components\AuthGuard.tsx::AuthGuard` (1 edge(s))
- `C:\Users\abhinav.pandey.ASCENDION\Salesloft-POC\frontend\src\components\ProtectedRoute.tsx::ProtectedRoute` (1 edge(s))
- `C:\Users\abhinav.pandey.ASCENDION\Salesloft-POC\frontend\src\pages\AccessDeniedPage.tsx::AccessDeniedPage` (1 edge(s))
