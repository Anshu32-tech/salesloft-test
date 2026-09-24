# pages-page

## Overview

Directory-based community: frontend/src/pages

- **Size**: 11 nodes
- **Cohesion**: 0.0476
- **Dominant Language**: tsx

## Members

| Name | Kind | File | Lines |
|------|------|------|-------|
| AccessDeniedPage | Function | C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Vista_POC\frontend\src\pages\AccessDeniedPage.tsx | 4-46 |
| handleGoBack | Function | C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Vista_POC\frontend\src\pages\AccessDeniedPage.tsx | 8-11 |
| LoginPage | Function | C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Vista_POC\frontend\src\pages\LoginPage.tsx | 7-148 |
| validateForm | Function | C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Vista_POC\frontend\src\pages\LoginPage.tsx | 21-34 |
| handleSubmit | Function | C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Vista_POC\frontend\src\pages\LoginPage.tsx | 36-61 |
| handleInputChange | Function | C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Vista_POC\frontend\src\pages\LoginPage.tsx | 63-68 |
| prev | Function | C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Vista_POC\frontend\src\pages\LoginPage.tsx | 66-66 |
| ManagerDashboardPage | Function | C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Vista_POC\frontend\src\pages\ManagerDashboardPage.tsx | 3-39 |
| MySchedulePage | Function | C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Vista_POC\frontend\src\pages\MySchedulePage.tsx | 3-46 |
| SessionExpiredPage | Function | C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Vista_POC\frontend\src\pages\SessionExpiredPage.tsx | 5-50 |
| handleLogin | Function | C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Vista_POC\frontend\src\pages\SessionExpiredPage.tsx | 13-15 |

## Execution Flows

- **App** (criticality: 0.77, depth: 3)
- **handleSubmit** (criticality: 0.76, depth: 1)

## Dependencies

### Outgoing

- `C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Vista_POC\frontend\src\hooks\useAuth.tsx::useAuth` (5 edge(s))
- `useState` (4 edge(s))
- `useNavigate` (3 edge(s))
- `navigate` (3 edge(s))
- `setErrors` (2 edge(s))
- `setErrorMessage` (2 edge(s))
- `setIsLoading` (2 edge(s))
- `trim` (2 edge(s))
- `C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Vista_POC\frontend\src\tests\app.test.tsx::it:renders access denied message@L199` (1 edge(s))
- `C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Vista_POC\frontend\src\tests\app.test.tsx::it:navigates back to dashboard on button click@L220` (1 edge(s))
- `useLocation` (1 edge(s))
- `C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Vista_POC\frontend\src\tests\app.test.tsx::it:renders login form@L357` (1 edge(s))
- `C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Vista_POC\frontend\src\tests\app.test.tsx::it:shows validation errors on empty submit@L371` (1 edge(s))
- `setFormData` (1 edge(s))
- `preventDefault` (1 edge(s))

### Incoming

- `C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Vista_POC\frontend\src\pages\LoginPage.tsx` (6 edge(s))
- `C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Vista_POC\frontend\src\App.tsx::App` (5 edge(s))
- `C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Vista_POC\frontend\src\pages\AccessDeniedPage.tsx` (2 edge(s))
- `C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Vista_POC\frontend\src\pages\SessionExpiredPage.tsx` (2 edge(s))
- `C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Vista_POC\frontend\src\tests\app.test.tsx::it:renders access denied message@L199` (1 edge(s))
- `C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Vista_POC\frontend\src\tests\app.test.tsx::it:navigates back to dashboard on button click@L220` (1 edge(s))
- `C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Vista_POC\frontend\src\tests\app.test.tsx::it:renders login form@L357` (1 edge(s))
- `C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Vista_POC\frontend\src\tests\app.test.tsx::it:shows validation errors on empty submit@L371` (1 edge(s))
- `C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Vista_POC\frontend\src\pages\ManagerDashboardPage.tsx` (1 edge(s))
- `C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Vista_POC\frontend\src\pages\MySchedulePage.tsx` (1 edge(s))
- `C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Vista_POC\frontend\src\tests\app.test.tsx::it:renders session expired message@L243` (1 edge(s))
- `C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Vista_POC\frontend\src\tests\app.test.tsx::it:clears auth state on mount@L256` (1 edge(s))
