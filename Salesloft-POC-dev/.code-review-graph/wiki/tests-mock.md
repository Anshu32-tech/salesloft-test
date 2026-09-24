# tests-mock

## Overview

Directory-based community: frontend/src/tests

- **Size**: 11 nodes
- **Cohesion**: 0.0667
- **Dominant Language**: tsx

## Members

| Name | Kind | File | Lines |
|------|------|------|-------|
| mockWindowLocation | Function | E:\AAVA\testing\Salesloft-POC\frontend\src\tests\app.test.tsx | 52-58 |
| beforeEach@L60 | Test | E:\AAVA\testing\Salesloft-POC\frontend\src\tests\app.test.tsx | 60-63 |
| afterEach@L65 | Test | E:\AAVA\testing\Salesloft-POC\frontend\src\tests\app.test.tsx | 65-74 |
| describe:StaffManagementPage@L76 | Test | E:\AAVA\testing\Salesloft-POC\frontend\src\tests\app.test.tsx | 76-165 |
| it:renders staff management page@L77 | Test | E:\AAVA\testing\Salesloft-POC\frontend\src\tests\app.test.tsx | 77-90 |
| it:shows error when API call fails with 401@L92 | Test | E:\AAVA\testing\Salesloft-POC\frontend\src\tests\app.test.tsx | 92-112 |
| it:shows error when API call fails with 403@L114 | Test | E:\AAVA\testing\Salesloft-POC\frontend\src\tests\app.test.tsx | 114-134 |
| it:creates new staff member on form submit@L136 | Test | E:\AAVA\testing\Salesloft-POC\frontend\src\tests\app.test.tsx | 136-164 |
| describe:staffApi@L167 | Test | E:\AAVA\testing\Salesloft-POC\frontend\src\tests\app.test.tsx | 167-211 |
| it:includes Authorization header in requests@L168 | Test | E:\AAVA\testing\Salesloft-POC\frontend\src\tests\app.test.tsx | 168-185 |
| it:handles 401 response by clearing token@L187 | Test | E:\AAVA\testing\Salesloft-POC\frontend\src\tests\app.test.tsx | 187-210 |

## Execution Flows

No execution flows pass through this community.

## Dependencies

### Outgoing

- `expect` (10 edge(s))
- `waitFor` (6 edge(s))
- `getByText` (6 edge(s))
- `toBeInTheDocument` (5 edge(s))
- `get` (5 edge(s))
- `render` (4 edge(s))
- `MemoryRouter` (4 edge(s))
- `E:\AAVA\testing\Salesloft-POC\frontend\src\hooks\useAuth.tsx::AuthProvider` (4 edge(s))
- `E:\AAVA\testing\Salesloft-POC\frontend\src\pages\StaffManagementPage.tsx::StaffManagementPage` (4 edge(s))
- `use` (4 edge(s))
- `toBe` (4 edge(s))
- `getByLabelText` (3 edge(s))
- `json` (3 edge(s))
- `defineProperty` (2 edge(s))
- `setItem` (2 edge(s))

### Incoming

- `expect` (10 edge(s))
- `waitFor` (6 edge(s))
- `getByText` (6 edge(s))
- `E:\AAVA\testing\Salesloft-POC\frontend\src\tests\app.test.tsx` (5 edge(s))
- `toBeInTheDocument` (5 edge(s))
- `get` (5 edge(s))
- `render` (4 edge(s))
- `MemoryRouter` (4 edge(s))
- `E:\AAVA\testing\Salesloft-POC\frontend\src\hooks\useAuth.tsx::AuthProvider` (4 edge(s))
- `E:\AAVA\testing\Salesloft-POC\frontend\src\pages\StaffManagementPage.tsx::StaffManagementPage` (4 edge(s))
- `use` (4 edge(s))
- `toBe` (4 edge(s))
- `getByLabelText` (3 edge(s))
- `json` (3 edge(s))
- `setItem` (2 edge(s))
