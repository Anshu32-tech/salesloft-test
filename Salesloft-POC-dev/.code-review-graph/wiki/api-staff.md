# api-staff

## Overview

Directory-based community: frontend/src/api

- **Size**: 12 nodes
- **Cohesion**: 0.0678
- **Dominant Language**: typescript

## Members

| Name | Kind | File | Lines |
|------|------|------|-------|
| response | Function | E:\AAVA\testing\Salesloft-POC\frontend\src\api\authApi.ts | 24-24 |
| login | Function | E:\AAVA\testing\Salesloft-POC\frontend\src\api\authApi.ts | 44-47 |
| getMySchedule | Function | E:\AAVA\testing\Salesloft-POC\frontend\src\api\scheduleApi.ts | 4-28 |
| validateSession | Function | E:\AAVA\testing\Salesloft-POC\frontend\src\api\sessionApi.ts | 4-28 |
| logout | Function | E:\AAVA\testing\Salesloft-POC\frontend\src\api\sessionApi.ts | 30-54 |
| getMyShiftRequests | Function | E:\AAVA\testing\Salesloft-POC\frontend\src\api\shiftRequestApi.ts | 4-28 |
| createShiftRequest | Function | E:\AAVA\testing\Salesloft-POC\frontend\src\api\shiftRequestApi.ts | 30-54 |
| getAuthToken | Function | E:\AAVA\testing\Salesloft-POC\frontend\src\api\staffApi.ts | 35-46 |
| createStaff | Function | E:\AAVA\testing\Salesloft-POC\frontend\src\api\staffApi.ts | 48-66 |
| listStaff | Function | E:\AAVA\testing\Salesloft-POC\frontend\src\api\staffApi.ts | 68-93 |
| updateStaff | Function | E:\AAVA\testing\Salesloft-POC\frontend\src\api\staffApi.ts | 95-113 |
| deactivateStaff | Function | E:\AAVA\testing\Salesloft-POC\frontend\src\api\staffApi.ts | 115-131 |

## Execution Flows

- **handleSubmit** (criticality: 0.76, depth: 1)
- **App** (criticality: 0.75, depth: 3)
- **createStaff** (criticality: 0.48, depth: 1)
- **listStaff** (criticality: 0.48, depth: 1)

## Dependencies

### Outgoing

- `getItem` (6 edge(s))
- `parse` (6 edge(s))
- `fetch` (4 edge(s))
- `text` (4 edge(s))
- `json` (4 edge(s))
- `append` (4 edge(s))
- `toString` (3 edge(s))
- `stringify` (2 edge(s))
- `E:\AAVA\testing\Salesloft-POC\frontend\src\tests\app.test.tsx::it:deactivateStaff calls DELETE endpoint@L319` (1 edge(s))
- `E:\AAVA\testing\Salesloft-POC\frontend\src\tests\app.test.tsx::it:deactivateStaff throws error on failure@L346` (1 edge(s))
- `E:\AAVA\testing\Salesloft-POC\frontend\src\tests\app.test.tsx::it:updateStaff calls PUT endpoint with correct data@L266` (1 edge(s))
- `E:\AAVA\testing\Salesloft-POC\frontend\src\tests\app.test.tsx::it:updateStaff throws error on failure@L302` (1 edge(s))

### Incoming

- `E:\AAVA\testing\Salesloft-POC\frontend\src\api\staffApi.ts` (5 edge(s))
- `E:\AAVA\testing\Salesloft-POC\frontend\src\api\authApi.ts` (2 edge(s))
- `E:\AAVA\testing\Salesloft-POC\frontend\src\api\sessionApi.ts` (2 edge(s))
- `E:\AAVA\testing\Salesloft-POC\frontend\src\api\shiftRequestApi.ts` (2 edge(s))
- `E:\AAVA\testing\Salesloft-POC\frontend\src\pages\LoginPage.tsx::handleSubmit` (1 edge(s))
- `E:\AAVA\testing\Salesloft-POC\frontend\src\api\scheduleApi.ts` (1 edge(s))
- `E:\AAVA\testing\Salesloft-POC\frontend\src\components\AuthGuard.tsx::validate` (1 edge(s))
- `E:\AAVA\testing\Salesloft-POC\frontend\src\tests\app.test.tsx::it:deactivateStaff calls DELETE endpoint@L319` (1 edge(s))
- `E:\AAVA\testing\Salesloft-POC\frontend\src\tests\app.test.tsx::it:deactivateStaff throws error on failure@L346` (1 edge(s))
- `E:\AAVA\testing\Salesloft-POC\frontend\src\tests\app.test.tsx::it:updateStaff calls PUT endpoint with correct data@L266` (1 edge(s))
- `E:\AAVA\testing\Salesloft-POC\frontend\src\tests\app.test.tsx::it:updateStaff throws error on failure@L302` (1 edge(s))
