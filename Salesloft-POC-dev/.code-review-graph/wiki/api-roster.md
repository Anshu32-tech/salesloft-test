# api-roster

## Overview

Directory-based community: frontend/src/api

- **Size**: 37 nodes
- **Cohesion**: 0.0000
- **Dominant Language**: typescript

## Members

| Name | Kind | File | Lines |
|------|------|------|-------|
| retrieveAuditEntries | Function | E:\AAVA\testing\Salesloft-POC\frontend\src\api\auditApi.ts | 8-54 |
| login | Function | E:\AAVA\testing\Salesloft-POC\frontend\src\api\authApi.ts | 77-82 |
| signup | Function | E:\AAVA\testing\Salesloft-POC\frontend\src\api\authApi.ts | 84-89 |
| createHoliday | Function | E:\AAVA\testing\Salesloft-POC\frontend\src\api\holidayApi.ts | 16-19 |
| updateHoliday | Function | E:\AAVA\testing\Salesloft-POC\frontend\src\api\holidayApi.ts | 21-24 |
| listHolidays | Function | E:\AAVA\testing\Salesloft-POC\frontend\src\api\holidayApi.ts | 26-39 |
| uploadHolidays | Function | E:\AAVA\testing\Salesloft-POC\frontend\src\api\holidayApi.ts | 41-49 |
| deleteHoliday | Function | E:\AAVA\testing\Salesloft-POC\frontend\src\api\holidayApi.ts | 51-54 |
| createLaborLawRule | Function | E:\AAVA\testing\Salesloft-POC\frontend\src\api\laborLawRuleApi.ts | 12-21 |
| updateLaborLawRule | Function | E:\AAVA\testing\Salesloft-POC\frontend\src\api\laborLawRuleApi.ts | 23-33 |
| getLaborLawRules | Function | E:\AAVA\testing\Salesloft-POC\frontend\src\api\laborLawRuleApi.ts | 35-64 |
| lookupLaborLawRules | Function | E:\AAVA\testing\Salesloft-POC\frontend\src\api\laborLawRuleApi.ts | 66-83 |
| uploadLaborLawRules | Function | E:\AAVA\testing\Salesloft-POC\frontend\src\api\laborLawRuleApi.ts | 85-102 |
| getRosterByWeek | Function | E:\AAVA\testing\Salesloft-POC\frontend\src\api\rosterApi.ts | 12-58 |
| saveDraftRoster | Function | E:\AAVA\testing\Salesloft-POC\frontend\src\api\rosterApi.ts | 60-101 |
| getRosterStatus | Function | E:\AAVA\testing\Salesloft-POC\frontend\src\api\rosterApi.ts | 103-144 |
| publishRoster | Function | E:\AAVA\testing\Salesloft-POC\frontend\src\api\rosterApi.ts | 146-193 |
| exportRosterToCsv | Function | E:\AAVA\testing\Salesloft-POC\frontend\src\api\rosterExportApi.ts | 8-97 |
| getMySchedule | Function | E:\AAVA\testing\Salesloft-POC\frontend\src\api\scheduleApi.ts | 4-38 |
| validateSession | Function | E:\AAVA\testing\Salesloft-POC\frontend\src\api\sessionApi.ts | 4-28 |
| logout | Function | E:\AAVA\testing\Salesloft-POC\frontend\src\api\sessionApi.ts | 30-54 |
| createShift | Function | E:\AAVA\testing\Salesloft-POC\frontend\src\api\shiftApi.ts | 5-14 |
| updateShift | Function | E:\AAVA\testing\Salesloft-POC\frontend\src\api\shiftApi.ts | 16-25 |
| deleteShift | Function | E:\AAVA\testing\Salesloft-POC\frontend\src\api\shiftApi.ts | 27-36 |
| listShifts | Function | E:\AAVA\testing\Salesloft-POC\frontend\src\api\shiftApi.ts | 38-54 |
| getShift | Function | E:\AAVA\testing\Salesloft-POC\frontend\src\api\shiftApi.ts | 56-65 |
| createShiftRequest | Function | E:\AAVA\testing\Salesloft-POC\frontend\src\api\shiftRequestApi.ts | 8-38 |
| getMyShiftRequests | Function | E:\AAVA\testing\Salesloft-POC\frontend\src\api\shiftRequestApi.ts | 40-67 |
| getPendingRequests | Function | E:\AAVA\testing\Salesloft-POC\frontend\src\api\shiftRequestReviewApi.ts | 9-55 |
| approveRequest | Function | E:\AAVA\testing\Salesloft-POC\frontend\src\api\shiftRequestReviewApi.ts | 57-93 |
| rejectRequest | Function | E:\AAVA\testing\Salesloft-POC\frontend\src\api\shiftRequestReviewApi.ts | 95-131 |
| createStaff | Function | E:\AAVA\testing\Salesloft-POC\frontend\src\api\staffApi.ts | 35-38 |
| listStaff | Function | E:\AAVA\testing\Salesloft-POC\frontend\src\api\staffApi.ts | 40-49 |
| updateStaff | Function | E:\AAVA\testing\Salesloft-POC\frontend\src\api\staffApi.ts | 51-54 |
| deactivateStaff | Function | E:\AAVA\testing\Salesloft-POC\frontend\src\api\staffApi.ts | 56-59 |

## Execution Flows

- **handleSubmit** (criticality: 0.80, depth: 2)
- **handleSubmit** (criticality: 0.80, depth: 2)
- **App** (criticality: 0.77, depth: 5)
- **handleSubmit** (criticality: 0.69, depth: 1)
- **handleWeekChange** (criticality: 0.65, depth: 4)
- **handleDeleteConfirm** (criticality: 0.58, depth: 3)
- **handleFormSubmit** (criticality: 0.57, depth: 3)
- **listShifts** (criticality: 0.51, depth: 2)
- **getShift** (criticality: 0.51, depth: 2)
- **handleKeyDown** (criticality: 0.45, depth: 2)
- *... and 7 more flows.*

## Dependencies

### Outgoing

- `append` (36 edge(s))
- `toString` (15 edge(s))
- `parse` (14 edge(s))
- `getItem` (13 edge(s))
- `E:\AAVA\testing\Salesloft-POC\frontend\src\hooks\useTelemetry.ts::trackActionSuccess` (11 edge(s))
- `E:\AAVA\testing\Salesloft-POC\frontend\src\hooks\useTelemetry.ts::trackActionFailure` (9 edge(s))
- `E:\AAVA\testing\Salesloft-POC\frontend\src\utils\correlationId.ts::setLastCorrelationId` (8 edge(s))
- `includes` (5 edge(s))
- `post` (1 edge(s))
- `split` (1 edge(s))
- `toISOString` (1 edge(s))
- `match` (1 edge(s))
- `replace` (1 edge(s))
- `createObjectURL` (1 edge(s))
- `createElement` (1 edge(s))

### Incoming

- `E:\AAVA\testing\Salesloft-POC\frontend\src\api\holidayApi.ts` (5 edge(s))
- `E:\AAVA\testing\Salesloft-POC\frontend\src\api\laborLawRuleApi.ts` (5 edge(s))
- `E:\AAVA\testing\Salesloft-POC\frontend\src\api\shiftApi.ts` (5 edge(s))
- `E:\AAVA\testing\Salesloft-POC\frontend\src\api\rosterApi.ts` (4 edge(s))
- `E:\AAVA\testing\Salesloft-POC\frontend\src\hooks\useRoster.ts::useRoster` (4 edge(s))
- `E:\AAVA\testing\Salesloft-POC\frontend\src\api\staffApi.ts` (4 edge(s))
- `E:\AAVA\testing\Salesloft-POC\frontend\src\api\shiftRequestReviewApi.ts` (3 edge(s))
- `E:\AAVA\testing\Salesloft-POC\frontend\src\hooks\useManagerRequestReview.ts::useManagerRequestReview` (3 edge(s))
- `E:\AAVA\testing\Salesloft-POC\frontend\src\api\authApi.ts` (2 edge(s))
- `E:\AAVA\testing\Salesloft-POC\frontend\src\pages\ReferenceDataPage.tsx::handleFormSubmit` (2 edge(s))
- `E:\AAVA\testing\Salesloft-POC\frontend\src\pages\LaborLawRulesPage.tsx::handleFormSubmit` (2 edge(s))
- `E:\AAVA\testing\Salesloft-POC\frontend\src\api\sessionApi.ts` (2 edge(s))
- `E:\AAVA\testing\Salesloft-POC\frontend\src\pages\ShiftManagementPage.tsx::handleFormSubmit` (2 edge(s))
- `E:\AAVA\testing\Salesloft-POC\frontend\src\api\shiftRequestApi.ts` (2 edge(s))
- `E:\AAVA\testing\Salesloft-POC\frontend\src\hooks\useStaff.ts::useStaff` (2 edge(s))
