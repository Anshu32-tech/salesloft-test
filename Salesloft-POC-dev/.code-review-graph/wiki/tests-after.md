# tests-after

## Overview

Directory-based community: frontend/src/tests

- **Size**: 11 nodes
- **Cohesion**: 0.0351
- **Dominant Language**: tsx

## Members

| Name | Kind | File | Lines |
|------|------|------|-------|
| beforeAll@L52 | Test | E:\AAVA\testing\Salesloft-POC\frontend\src\tests\app.test.tsx | 52-52 |
| afterEach@L53 | Test | E:\AAVA\testing\Salesloft-POC\frontend\src\tests\app.test.tsx | 53-53 |
| afterAll@L54 | Test | E:\AAVA\testing\Salesloft-POC\frontend\src\tests\app.test.tsx | 54-54 |
| describe:HolidayTable@L56 | Test | E:\AAVA\testing\Salesloft-POC\frontend\src\tests\app.test.tsx | 56-111 |
| test:renders holiday table with data@L57 | Test | E:\AAVA\testing\Salesloft-POC\frontend\src\tests\app.test.tsx | 57-84 |
| test:shows loading state@L86 | Test | E:\AAVA\testing\Salesloft-POC\frontend\src\tests\app.test.tsx | 86-97 |
| test:shows empty state when no holidays@L99 | Test | E:\AAVA\testing\Salesloft-POC\frontend\src\tests\app.test.tsx | 99-110 |
| describe:HolidayForm@L113 | Test | E:\AAVA\testing\Salesloft-POC\frontend\src\tests\app.test.tsx | 113-179 |
| test:renders form fields@L114 | Test | E:\AAVA\testing\Salesloft-POC\frontend\src\tests\app.test.tsx | 114-127 |
| test:validates required fields@L129 | Test | E:\AAVA\testing\Salesloft-POC\frontend\src\tests\app.test.tsx | 129-147 |
| test:submits form with valid data@L149 | Test | E:\AAVA\testing\Salesloft-POC\frontend\src\tests\app.test.tsx | 149-178 |

## Execution Flows

No execution flows pass through this community.

## Dependencies

### Outgoing

- `fn` (12 edge(s))
- `expect` (12 edge(s))
- `toBeInTheDocument` (10 edge(s))
- `getByLabelText` (10 edge(s))
- `getByText` (7 edge(s))
- `render` (6 edge(s))
- `type` (5 edge(s))
- `E:\AAVA\testing\Salesloft-POC\frontend\src\components\HolidayForm.tsx::HolidayForm` (3 edge(s))
- `E:\AAVA\testing\Salesloft-POC\frontend\src\components\HolidayTable.tsx::HolidayTable` (3 edge(s))
- `setup` (2 edge(s))
- `click` (2 edge(s))
- `waitFor` (2 edge(s))
- `close` (1 edge(s))
- `resetHandlers` (1 edge(s))
- `listen` (1 edge(s))

### Incoming

- `fn` (12 edge(s))
- `expect` (12 edge(s))
- `toBeInTheDocument` (10 edge(s))
- `getByLabelText` (10 edge(s))
- `getByText` (7 edge(s))
- `render` (6 edge(s))
- `E:\AAVA\testing\Salesloft-POC\frontend\src\tests\app.test.tsx` (5 edge(s))
- `type` (5 edge(s))
- `E:\AAVA\testing\Salesloft-POC\frontend\src\components\HolidayForm.tsx::HolidayForm` (3 edge(s))
- `E:\AAVA\testing\Salesloft-POC\frontend\src\components\HolidayTable.tsx::HolidayTable` (3 edge(s))
- `setup` (2 edge(s))
- `click` (2 edge(s))
- `waitFor` (2 edge(s))
- `close` (1 edge(s))
- `resetHandlers` (1 edge(s))
