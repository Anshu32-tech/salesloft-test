# tests-describe:staff

## Overview

Directory-based community: frontend/src/tests

- **Size**: 10 nodes
- **Cohesion**: 0.0333
- **Dominant Language**: tsx

## Members

| Name | Kind | File | Lines |
|------|------|------|-------|
| beforeEach@L57 | Test | D:\Vista-POC\Salesloft-POC\frontend\src\tests\app.test.tsx | 57-60 |
| afterEach@L62 | Test | D:\Vista-POC\Salesloft-POC\frontend\src\tests\app.test.tsx | 62-66 |
| describe:StaffManagementPage@L68 | Test | D:\Vista-POC\Salesloft-POC\frontend\src\tests\app.test.tsx | 68-152 |
| it:renders staff management page@L69 | Test | D:\Vista-POC\Salesloft-POC\frontend\src\tests\app.test.tsx | 69-80 |
| it:shows error when API call fails with 401@L82 | Test | D:\Vista-POC\Salesloft-POC\frontend\src\tests\app.test.tsx | 82-102 |
| it:shows error when API call fails with 403@L104 | Test | D:\Vista-POC\Salesloft-POC\frontend\src\tests\app.test.tsx | 104-123 |
| it:creates new staff member on form submit@L125 | Test | D:\Vista-POC\Salesloft-POC\frontend\src\tests\app.test.tsx | 125-151 |
| describe:staffApi@L154 | Test | D:\Vista-POC\Salesloft-POC\frontend\src\tests\app.test.tsx | 154-198 |
| it:includes Authorization header in requests@L155 | Test | D:\Vista-POC\Salesloft-POC\frontend\src\tests\app.test.tsx | 155-172 |
| it:handles 401 response by clearing token@L174 | Test | D:\Vista-POC\Salesloft-POC\frontend\src\tests\app.test.tsx | 174-197 |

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
- `AuthProvider` (4 edge(s))
- `D:\Vista-POC\Salesloft-POC\frontend\src\pages\StaffManagementPage.tsx::StaffManagementPage` (4 edge(s))
- `use` (4 edge(s))
- `res` (4 edge(s))
- `status` (4 edge(s))
- `toBe` (4 edge(s))
- `getByLabelText` (3 edge(s))
- `json` (3 edge(s))
- `setItem` (2 edge(s))

### Incoming

- `expect` (10 edge(s))
- `waitFor` (6 edge(s))
- `getByText` (6 edge(s))
- `toBeInTheDocument` (5 edge(s))
- `get` (5 edge(s))
- `D:\Vista-POC\Salesloft-POC\frontend\src\tests\app.test.tsx` (4 edge(s))
- `render` (4 edge(s))
- `AuthProvider` (4 edge(s))
- `D:\Vista-POC\Salesloft-POC\frontend\src\pages\StaffManagementPage.tsx::StaffManagementPage` (4 edge(s))
- `use` (4 edge(s))
- `res` (4 edge(s))
- `status` (4 edge(s))
- `toBe` (4 edge(s))
- `getByLabelText` (3 edge(s))
- `json` (3 edge(s))
