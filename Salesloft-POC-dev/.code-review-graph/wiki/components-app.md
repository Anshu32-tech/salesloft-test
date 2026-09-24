# components-app

## Overview

Directory-based community: frontend/src/components

- **Size**: 5 nodes
- **Cohesion**: 0.0139
- **Dominant Language**: tsx

## Members

| Name | Kind | File | Lines |
|------|------|------|-------|
| AppShell | Function | C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Vista_POC\frontend\src\components\AppShell.tsx | 10-86 |
| handleLogout | Function | C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Vista_POC\frontend\src\components\AppShell.tsx | 15-24 |
| AuthGuard | Function | C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Vista_POC\frontend\src\components\AuthGuard.tsx | 10-59 |
| validate | Function | C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Vista_POC\frontend\src\components\AuthGuard.tsx | 16-43 |
| ProtectedRoute | Function | C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Vista_POC\frontend\src\components\ProtectedRoute.tsx | 10-23 |

## Execution Flows

- **App** (criticality: 0.77, depth: 3)

## Dependencies

### Outgoing

- `navigate` (4 edge(s))
- `C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Vista_POC\frontend\src\hooks\useAuth.tsx::useAuth` (3 edge(s))
- `logout` (3 edge(s))
- `useNavigate` (2 edge(s))
- `useLocation` (2 edge(s))
- `setIsValidating` (2 edge(s))
- `Navigate` (2 edge(s))
- `map` (1 edge(s))
- `C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Vista_POC\frontend\src\tests\app.test.tsx::it:renders manager navigation menu@L280` (1 edge(s))
- `C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Vista_POC\frontend\src\tests\app.test.tsx::it:renders staff navigation menu@L304` (1 edge(s))
- `C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Vista_POC\frontend\src\tests\app.test.tsx::it:calls logout API on logout button click@L328` (1 edge(s))
- `C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Vista_POC\frontend\src\api\sessionApi.ts::logoutApi` (1 edge(s))
- `error` (1 edge(s))
- `useState` (1 edge(s))
- `useEffect` (1 edge(s))

### Incoming

- `C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Vista_POC\frontend\src\App.tsx::App` (23 edge(s))
- `C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Vista_POC\frontend\src\components\AppShell.tsx` (2 edge(s))
- `C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Vista_POC\frontend\src\components\AuthGuard.tsx` (2 edge(s))
- `C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Vista_POC\frontend\src\tests\app.test.tsx::it:renders manager navigation menu@L280` (1 edge(s))
- `C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Vista_POC\frontend\src\tests\app.test.tsx::it:renders staff navigation menu@L304` (1 edge(s))
- `C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Vista_POC\frontend\src\tests\app.test.tsx::it:calls logout API on logout button click@L328` (1 edge(s))
- `C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Vista_POC\frontend\src\tests\app.test.tsx::it:validates session on mount@L151` (1 edge(s))
- `C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Vista_POC\frontend\src\tests\app.test.tsx::it:shows loading state during validation@L175` (1 edge(s))
- `C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Vista_POC\frontend\src\tests\app.test.tsx::it:handles 401 error from session validation@L391` (1 edge(s))
- `C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Vista_POC\frontend\src\components\ProtectedRoute.tsx` (1 edge(s))
- `C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Vista_POC\frontend\src\tests\app.test.tsx::it:renders children when authenticated@L91` (1 edge(s))
- `C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Vista_POC\frontend\src\tests\app.test.tsx::it:redirects to login when not authenticated@L113` (1 edge(s))
- `C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Vista_POC\frontend\src\tests\app.test.tsx::it:redirects to access denied when role mismatch@L127` (1 edge(s))
