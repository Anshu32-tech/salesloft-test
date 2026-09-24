# utils-correlation

## Overview

Directory-based community: frontend/src/utils

- **Size**: 5 nodes
- **Cohesion**: 0.0000
- **Dominant Language**: typescript

## Members

| Name | Kind | File | Lines |
|------|------|------|-------|
| extractCorrelationId | Function | E:\AAVA\testing\Salesloft-POC\frontend\src\utils\correlationId.ts | 3-9 |
| extractCorrelationIdFromError | Function | E:\AAVA\testing\Salesloft-POC\frontend\src\utils\correlationId.ts | 11-21 |
| setLastCorrelationId | Function | E:\AAVA\testing\Salesloft-POC\frontend\src\utils\correlationId.ts | 23-25 |
| getLastCorrelationId | Function | E:\AAVA\testing\Salesloft-POC\frontend\src\utils\correlationId.ts | 27-29 |
| clearLastCorrelationId | Function | E:\AAVA\testing\Salesloft-POC\frontend\src\utils\correlationId.ts | 31-33 |

## Execution Flows

- **App** (criticality: 0.77, depth: 5)
- **handleWeekChange** (criticality: 0.65, depth: 4)
- **componentDidCatch** (criticality: 0.35, depth: 1)
- **componentDidCatch** (criticality: 0.35, depth: 1)

## Dependencies

### Outgoing

- `get` (1 edge(s))

### Incoming

- `E:\AAVA\testing\Salesloft-POC\frontend\src\utils\correlationId.ts` (5 edge(s))
- `E:\AAVA\testing\Salesloft-POC\frontend\src\api\authApi.ts` (3 edge(s))
- `E:\AAVA\testing\Salesloft-POC\frontend\src\api\rosterApi.ts::getRosterByWeek` (2 edge(s))
- `E:\AAVA\testing\Salesloft-POC\frontend\src\api\rosterApi.ts::saveDraftRoster` (2 edge(s))
- `E:\AAVA\testing\Salesloft-POC\frontend\src\api\rosterApi.ts::getRosterStatus` (2 edge(s))
- `E:\AAVA\testing\Salesloft-POC\frontend\src\api\rosterApi.ts::publishRoster` (2 edge(s))
- `E:\AAVA\testing\Salesloft-POC\frontend\src\components\ErrorBoundary.tsx::ErrorBoundary.componentDidCatch` (1 edge(s))
- `E:\AAVA\testing\Salesloft-POC\frontend\src\components\WorkspaceErrorBoundary.tsx::WorkspaceErrorBoundary.componentDidCatch` (1 edge(s))
