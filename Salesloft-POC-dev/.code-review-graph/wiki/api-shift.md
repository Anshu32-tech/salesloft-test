# api-shift

## Overview

Directory-based community: frontend/src/api

- **Size**: 28 nodes
- **Cohesion**: 0.0506
- **Dominant Language**: typescript

## Members

| Name | Kind | File | Lines |
|------|------|------|-------|
| retrieveAuditEntries | Function | E:\AAVA\testing\Salesloft-POC\frontend\src\api\auditApi.ts | 5-65 |
| response | Function | E:\AAVA\testing\Salesloft-POC\frontend\src\api\authApi.ts | 24-24 |
| login | Function | E:\AAVA\testing\Salesloft-POC\frontend\src\api\authApi.ts | 44-47 |
| getComplianceResults | Function | E:\AAVA\testing\Salesloft-POC\frontend\src\api\complianceApi.ts | 4-46 |
| getRosterByWeek | Function | E:\AAVA\testing\Salesloft-POC\frontend\src\api\rosterApi.ts | 10-41 |
| saveDraftRoster | Function | E:\AAVA\testing\Salesloft-POC\frontend\src\api\rosterApi.ts | 43-69 |
| getRosterStatus | Function | E:\AAVA\testing\Salesloft-POC\frontend\src\api\rosterApi.ts | 71-97 |
| publishRoster | Function | E:\AAVA\testing\Salesloft-POC\frontend\src\api\rosterApi.ts | 99-131 |
| generateRoster | Function | E:\AAVA\testing\Salesloft-POC\frontend\src\api\rosterGenerationApi.ts | 7-37 |
| getMySchedule | Function | E:\AAVA\testing\Salesloft-POC\frontend\src\api\scheduleApi.ts | 4-38 |
| validateSession | Function | E:\AAVA\testing\Salesloft-POC\frontend\src\api\sessionApi.ts | 4-28 |
| logout | Function | E:\AAVA\testing\Salesloft-POC\frontend\src\api\sessionApi.ts | 30-54 |
| getAuthToken | Function | E:\AAVA\testing\Salesloft-POC\frontend\src\api\shiftApi.ts | 5-16 |
| createShift | Function | E:\AAVA\testing\Salesloft-POC\frontend\src\api\shiftApi.ts | 18-37 |
| updateShift | Function | E:\AAVA\testing\Salesloft-POC\frontend\src\api\shiftApi.ts | 39-58 |
| deleteShift | Function | E:\AAVA\testing\Salesloft-POC\frontend\src\api\shiftApi.ts | 60-77 |
| listShifts | Function | E:\AAVA\testing\Salesloft-POC\frontend\src\api\shiftApi.ts | 79-103 |
| getShift | Function | E:\AAVA\testing\Salesloft-POC\frontend\src\api\shiftApi.ts | 105-122 |
| createShiftRequest | Function | E:\AAVA\testing\Salesloft-POC\frontend\src\api\shiftRequestApi.ts | 8-38 |
| getMyShiftRequests | Function | E:\AAVA\testing\Salesloft-POC\frontend\src\api\shiftRequestApi.ts | 40-67 |
| getPendingRequests | Function | E:\AAVA\testing\Salesloft-POC\frontend\src\api\shiftRequestReviewApi.ts | 9-55 |
| approveRequest | Function | E:\AAVA\testing\Salesloft-POC\frontend\src\api\shiftRequestReviewApi.ts | 57-93 |
| rejectRequest | Function | E:\AAVA\testing\Salesloft-POC\frontend\src\api\shiftRequestReviewApi.ts | 95-131 |
| getAuthToken | Function | E:\AAVA\testing\Salesloft-POC\frontend\src\api\staffApi.ts | 35-46 |
| createStaff | Function | E:\AAVA\testing\Salesloft-POC\frontend\src\api\staffApi.ts | 48-66 |
| listStaff | Function | E:\AAVA\testing\Salesloft-POC\frontend\src\api\staffApi.ts | 68-93 |
| updateStaff | Function | E:\AAVA\testing\Salesloft-POC\frontend\src\api\staffApi.ts | 95-113 |
| deactivateStaff | Function | E:\AAVA\testing\Salesloft-POC\frontend\src\api\staffApi.ts | 115-131 |

## Execution Flows

- **App** (criticality: 0.78, depth: 5)
- **handleSubmit** (criticality: 0.76, depth: 1)
- **handleSubmit** (criticality: 0.69, depth: 1)
- **handleDeleteConfirm** (criticality: 0.53, depth: 2)
- **handleFormSubmit** (criticality: 0.51, depth: 2)
- **listShifts** (criticality: 0.48, depth: 1)
- **getShift** (criticality: 0.48, depth: 1)
- **createStaff** (criticality: 0.48, depth: 1)
- **updateStaff** (criticality: 0.48, depth: 1)
- **deactivateStaff** (criticality: 0.48, depth: 1)
- *... and 4 more flows.*

## Dependencies

### Outgoing

- `append` (19 edge(s))
- `json` (17 edge(s))
- `getItem` (16 edge(s))
- `parse` (16 edge(s))
- `toString` (11 edge(s))
- `fetch` (10 edge(s))
- `catch` (7 edge(s))
- `randomUUID` (5 edge(s))
- `stringify` (4 edge(s))
- `text` (4 edge(s))
- `E:\AAVA\testing\Salesloft-POC\frontend\src\tests\app.test.tsx::test:retrieveAuditEntries returns data on successful call@L302` (1 edge(s))
- `E:\AAVA\testing\Salesloft-POC\frontend\src\tests\app.test.tsx::test:retrieveAuditEntries throws error on 400 response@L317` (1 edge(s))
- `E:\AAVA\testing\Salesloft-POC\frontend\src\tests\app.test.tsx::test:retrieveAuditEntries throws error on 403 response@L328` (1 edge(s))
- `E:\AAVA\testing\Salesloft-POC\frontend\src\tests\app.test.tsx::test:retrieveAuditEntries returns empty response on 404@L339` (1 edge(s))
- `E:\AAVA\testing\Salesloft-POC\frontend\src\tests\app.test.tsx::test:retrieveAuditEntries includes filter parameters in query string@L351` (1 edge(s))

### Incoming

- `E:\AAVA\testing\Salesloft-POC\frontend\src\api\shiftApi.ts` (6 edge(s))
- `E:\AAVA\testing\Salesloft-POC\frontend\src\api\staffApi.ts` (5 edge(s))
- `E:\AAVA\testing\Salesloft-POC\frontend\src\api\rosterApi.ts` (4 edge(s))
- `E:\AAVA\testing\Salesloft-POC\frontend\src\hooks\useRoster.ts::useRoster` (4 edge(s))
- `E:\AAVA\testing\Salesloft-POC\frontend\src\api\shiftRequestReviewApi.ts` (3 edge(s))
- `E:\AAVA\testing\Salesloft-POC\frontend\src\hooks\useManagerRequestReview.ts::useManagerRequestReview` (3 edge(s))
- `E:\AAVA\testing\Salesloft-POC\frontend\src\api\authApi.ts` (2 edge(s))
- `E:\AAVA\testing\Salesloft-POC\frontend\src\api\sessionApi.ts` (2 edge(s))
- `E:\AAVA\testing\Salesloft-POC\frontend\src\pages\ShiftManagementPage.tsx::handleFormSubmit` (2 edge(s))
- `E:\AAVA\testing\Salesloft-POC\frontend\src\api\shiftRequestApi.ts` (2 edge(s))
- `E:\AAVA\testing\Salesloft-POC\frontend\src\api\auditApi.ts` (1 edge(s))
- `E:\AAVA\testing\Salesloft-POC\frontend\src\pages\AuditHistoryPage.tsx::loadAuditEntries` (1 edge(s))
- `E:\AAVA\testing\Salesloft-POC\frontend\src\tests\app.test.tsx::test:retrieveAuditEntries returns data on successful call@L302` (1 edge(s))
- `E:\AAVA\testing\Salesloft-POC\frontend\src\tests\app.test.tsx::test:retrieveAuditEntries throws error on 400 response@L317` (1 edge(s))
- `E:\AAVA\testing\Salesloft-POC\frontend\src\tests\app.test.tsx::test:retrieveAuditEntries throws error on 403 response@L328` (1 edge(s))
