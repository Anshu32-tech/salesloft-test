# hooks-auth

## Overview

Directory-based community: frontend/src/hooks

- **Size**: 7 nodes
- **Cohesion**: 0.0602
- **Dominant Language**: tsx

## Members

| Name | Kind | File | Lines |
|------|------|------|-------|
| AuthProvider | Function | C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Vista_POC\frontend\src\hooks\useAuth.tsx | 17-101 |
| setAuthState | Function | C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Vista_POC\frontend\src\hooks\useAuth.tsx | 36-47 |
| logout | Function | C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Vista_POC\frontend\src\hooks\useAuth.tsx | 49-52 |
| validateSession | Function | C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Vista_POC\frontend\src\hooks\useAuth.tsx | 54-76 |
| useAuth | Function | C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Vista_POC\frontend\src\hooks\useAuth.tsx | 103-109 |
| useSession | Function | C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Vista_POC\frontend\src\hooks\useSession.ts | 13-47 |
| validate | Function | C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Vista_POC\frontend\src\hooks\useSession.ts | 19-34 |

## Execution Flows

- **App** (criticality: 0.77, depth: 3)
- **handleSubmit** (criticality: 0.76, depth: 1)
- **validateSession** (criticality: 0.61, depth: 1)
- **useSession** (criticality: 0.61, depth: 1)

## Dependencies

### Outgoing

- `useState` (5 edge(s))
- `removeItem` (3 edge(s))
- `useEffect` (2 edge(s))
- `setAuthStateInternal` (2 edge(s))
- `C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Vista_POC\frontend\src\api\sessionApi.ts::validateSessionApi` (2 edge(s))
- `setIsLoading` (2 edge(s))
- `setError` (2 edge(s))
- `setIsValid` (2 edge(s))
- `setUserContext` (2 edge(s))
- `getItem` (1 edge(s))
- `parse` (1 edge(s))
- `Provider` (1 edge(s))
- `C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Vista_POC\frontend\src\tests\app.test.tsx::it:renders children when authenticated@L91` (1 edge(s))
- `C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Vista_POC\frontend\src\tests\app.test.tsx::it:redirects to login when not authenticated@L113` (1 edge(s))
- `C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Vista_POC\frontend\src\tests\app.test.tsx::it:redirects to access denied when role mismatch@L127` (1 edge(s))

### Incoming

- `C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Vista_POC\frontend\src\hooks\useAuth.tsx` (5 edge(s))
- `C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Vista_POC\frontend\src\pages\SessionExpiredPage.tsx::SessionExpiredPage` (2 edge(s))
- `C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Vista_POC\frontend\src\hooks\useSession.ts` (2 edge(s))
- `C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Vista_POC\frontend\src\main.tsx` (1 edge(s))
- `C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Vista_POC\frontend\src\tests\app.test.tsx::it:renders children when authenticated@L91` (1 edge(s))
- `C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Vista_POC\frontend\src\tests\app.test.tsx::it:redirects to login when not authenticated@L113` (1 edge(s))
- `C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Vista_POC\frontend\src\tests\app.test.tsx::it:redirects to access denied when role mismatch@L127` (1 edge(s))
- `C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Vista_POC\frontend\src\tests\app.test.tsx::it:validates session on mount@L151` (1 edge(s))
- `C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Vista_POC\frontend\src\tests\app.test.tsx::it:shows loading state during validation@L175` (1 edge(s))
- `C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Vista_POC\frontend\src\tests\app.test.tsx::it:renders access denied message@L199` (1 edge(s))
- `C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Vista_POC\frontend\src\tests\app.test.tsx::it:navigates back to dashboard on button click@L220` (1 edge(s))
- `C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Vista_POC\frontend\src\tests\app.test.tsx::it:renders session expired message@L243` (1 edge(s))
- `C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Vista_POC\frontend\src\tests\app.test.tsx::it:clears auth state on mount@L256` (1 edge(s))
- `C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Vista_POC\frontend\src\tests\app.test.tsx::it:renders manager navigation menu@L280` (1 edge(s))
- `C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Vista_POC\frontend\src\tests\app.test.tsx::it:renders staff navigation menu@L304` (1 edge(s))
