# tests-result

## Overview

Directory-based community: frontend/src/tests

- **Size**: 19 nodes
- **Cohesion**: 0.0352
- **Dominant Language**: tsx

## Members

| Name | Kind | File | Lines |
|------|------|------|-------|
| beforeEach@L19 | Test | E:\AAVA\testing\Salesloft-POC\frontend\src\tests\app.test.tsx | 19-22 |
| afterEach@L24 | Test | E:\AAVA\testing\Salesloft-POC\frontend\src\tests\app.test.tsx | 24-28 |
| describe:RosterExportButton@L30 | Test | E:\AAVA\testing\Salesloft-POC\frontend\src\tests\app.test.tsx | 30-204 |
| it:renders export button@L31 | Test | E:\AAVA\testing\Salesloft-POC\frontend\src\tests\app.test.tsx | 31-34 |
| it:disables button when roster is not finalized@L36 | Test | E:\AAVA\testing\Salesloft-POC\frontend\src\tests\app.test.tsx | 36-40 |
| it:enables button when roster is finalized@L42 | Test | E:\AAVA\testing\Salesloft-POC\frontend\src\tests\app.test.tsx | 42-46 |
| it:enables button when roster is published@L48 | Test | E:\AAVA\testing\Salesloft-POC\frontend\src\tests\app.test.tsx | 48-52 |
| it:shows loading state during export@L54 | Test | E:\AAVA\testing\Salesloft-POC\frontend\src\tests\app.test.tsx | 54-63 |
| it:handles successful export@L65 | Test | E:\AAVA\testing\Salesloft-POC\frontend\src\tests\app.test.tsx | 65-76 |
| it:shows error when roster is not finalized@L78 | Test | E:\AAVA\testing\Salesloft-POC\frontend\src\tests\app.test.tsx | 78-97 |
| it:shows error when user is unauthorized@L99 | Test | E:\AAVA\testing\Salesloft-POC\frontend\src\tests\app.test.tsx | 99-118 |
| it:shows error when roster is not found@L120 | Test | E:\AAVA\testing\Salesloft-POC\frontend\src\tests\app.test.tsx | 120-139 |
| it:shows error when CSV generation fails@L141 | Test | E:\AAVA\testing\Salesloft-POC\frontend\src\tests\app.test.tsx | 141-160 |
| it:dismisses error when close button is clicked@L162 | Test | E:\AAVA\testing\Salesloft-POC\frontend\src\tests\app.test.tsx | 162-188 |
| it:is keyboard accessible@L190 | Test | E:\AAVA\testing\Salesloft-POC\frontend\src\tests\app.test.tsx | 190-203 |
| it:calls correct endpoint with authentication@L207 | Test | E:\AAVA\testing\Salesloft-POC\frontend\src\tests\app.test.tsx | 207-224 |
| it:handles network error@L226 | Test | E:\AAVA\testing\Salesloft-POC\frontend\src\tests\app.test.tsx | 226-237 |
| it:extracts filename from Content-Disposition header@L239 | Test | E:\AAVA\testing\Salesloft-POC\frontend\src\tests\app.test.tsx | 239-259 |
| result | Function | E:\AAVA\testing\Salesloft-POC\frontend\src\tests\app.test.tsx | 255-255 |

## Execution Flows

No execution flows pass through this community.

## Dependencies

### Outgoing

- `expect` (18 edge(s))
- `getByRole` (18 edge(s))
- `render` (12 edge(s))
- `E:\AAVA\testing\Salesloft-POC\frontend\src\components\RosterExportButton.tsx::RosterExportButton` (12 edge(s))
- `waitFor` (9 edge(s))
- `use` (8 edge(s))
- `post` (8 edge(s))
- `click` (8 edge(s))
- `res` (7 edge(s))
- `status` (7 edge(s))
- `setup` (7 edge(s))
- `toBeInTheDocument` (6 edge(s))
- `json` (5 edge(s))
- `toBeDisabled` (4 edge(s))
- `toHaveTextContent` (4 edge(s))

### Incoming

- `expect` (18 edge(s))
- `getByRole` (18 edge(s))
- `render` (12 edge(s))
- `E:\AAVA\testing\Salesloft-POC\frontend\src\components\RosterExportButton.tsx::RosterExportButton` (12 edge(s))
- `waitFor` (9 edge(s))
- `use` (8 edge(s))
- `post` (8 edge(s))
- `click` (8 edge(s))
- `E:\AAVA\testing\Salesloft-POC\frontend\src\tests\app.test.tsx` (7 edge(s))
- `res` (7 edge(s))
- `status` (7 edge(s))
- `setup` (7 edge(s))
- `toBeInTheDocument` (6 edge(s))
- `json` (5 edge(s))
- `toBeDisabled` (4 edge(s))
