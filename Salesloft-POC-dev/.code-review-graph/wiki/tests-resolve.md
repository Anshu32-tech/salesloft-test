# tests-resolve

## Overview

Directory-based community: frontend/src/tests

- **Size**: 28 nodes
- **Cohesion**: 0.0398
- **Dominant Language**: tsx

## Members

| Name | Kind | File | Lines |
|------|------|------|-------|
| beforeAll@L13 | Test | E:\AAVA\testing\Salesloft-POC\frontend\src\tests\app.test.tsx | 13-13 |
| afterEach@L14 | Test | E:\AAVA\testing\Salesloft-POC\frontend\src\tests\app.test.tsx | 14-14 |
| afterAll@L15 | Test | E:\AAVA\testing\Salesloft-POC\frontend\src\tests\app.test.tsx | 15-15 |
| describe:ComplianceReviewPanel@L17 | Test | E:\AAVA\testing\Salesloft-POC\frontend\src\tests\app.test.tsx | 17-204 |
| test:renders loading state while fetching compliance data@L18 | Test | E:\AAVA\testing\Salesloft-POC\frontend\src\tests\app.test.tsx | 18-36 |
| resolve | Function | E:\AAVA\testing\Salesloft-POC\frontend\src\tests\app.test.tsx | 21-21 |
| test:renders success state when no violations exist@L38 | Test | E:\AAVA\testing\Salesloft-POC\frontend\src\tests\app.test.tsx | 38-57 |
| test:renders warning state when non-blocking violations exist@L59 | Test | E:\AAVA\testing\Salesloft-POC\frontend\src\tests\app.test.tsx | 59-89 |
| test:renders blocking error state with PublishBlockedBanner@L91 | Test | E:\AAVA\testing\Salesloft-POC\frontend\src\tests\app.test.tsx | 91-122 |
| test:handles API failure with retry option@L124 | Test | E:\AAVA\testing\Salesloft-POC\frontend\src\tests\app.test.tsx | 124-140 |
| test:displays affected assignment and date when provided@L142 | Test | E:\AAVA\testing\Salesloft-POC\frontend\src\tests\app.test.tsx | 142-172 |
| test:shows placeholder when remediationHint is null@L174 | Test | E:\AAVA\testing\Salesloft-POC\frontend\src\tests\app.test.tsx | 174-203 |
| describe:PublishBlockedBanner@L206 | Test | E:\AAVA\testing\Salesloft-POC\frontend\src\tests\app.test.tsx | 206-235 |
| test:renders with correct violation counts@L207 | Test | E:\AAVA\testing\Salesloft-POC\frontend\src\tests\app.test.tsx | 207-214 |
| test:uses accessible design with aria labels@L216 | Test | E:\AAVA\testing\Salesloft-POC\frontend\src\tests\app.test.tsx | 216-222 |
| test:handles singular and plural counts correctly@L224 | Test | E:\AAVA\testing\Salesloft-POC\frontend\src\tests\app.test.tsx | 224-234 |
| describe:WeeklyRosterPage compliance integration@L237 | Test | E:\AAVA\testing\Salesloft-POC\frontend\src\tests\app.test.tsx | 237-464 |
| beforeEach@L238 | Test | E:\AAVA\testing\Salesloft-POC\frontend\src\tests\app.test.tsx | 238-243 |
| test:integrates ComplianceReviewPanel into page layout@L245 | Test | E:\AAVA\testing\Salesloft-POC\frontend\src\tests\app.test.tsx | 245-274 |
| test:handlePublishClick calls compliance API before showing modal@L276 | Test | E:\AAVA\testing\Salesloft-POC\frontend\src\tests\app.test.tsx | 276-321 |
| test:blocks publish when compliance check returns publishBlocked true@L323 | Test | E:\AAVA\testing\Salesloft-POC\frontend\src\tests\app.test.tsx | 323-379 |
| test:sets complianceStale flag on draft save@L381 | Test | E:\AAVA\testing\Salesloft-POC\frontend\src\tests\app.test.tsx | 381-420 |
| test:handles compliance API failure with retry option@L422 | Test | E:\AAVA\testing\Salesloft-POC\frontend\src\tests\app.test.tsx | 422-463 |
| describe:complianceApi@L466 | Test | E:\AAVA\testing\Salesloft-POC\frontend\src\tests\app.test.tsx | 466-537 |
| test:getComplianceResults returns typed response on success@L467 | Test | E:\AAVA\testing\Salesloft-POC\frontend\src\tests\app.test.tsx | 467-490 |
| test:getComplianceResults handles 404 error@L492 | Test | E:\AAVA\testing\Salesloft-POC\frontend\src\tests\app.test.tsx | 492-509 |
| test:getComplianceResults handles 500 error@L511 | Test | E:\AAVA\testing\Salesloft-POC\frontend\src\tests\app.test.tsx | 511-528 |
| test:getComplianceResults throws error when no auth token found@L530 | Test | E:\AAVA\testing\Salesloft-POC\frontend\src\tests\app.test.tsx | 530-536 |

## Execution Flows

No execution flows pass through this community.

## Dependencies

### Outgoing

- `expect` (39 edge(s))
- `toBeInTheDocument` (30 edge(s))
- `getByText` (24 edge(s))
- `json` (21 edge(s))
- `get` (20 edge(s))
- `use` (15 edge(s))
- `render` (15 edge(s))
- `waitFor` (15 edge(s))
- `getByRole` (10 edge(s))
- `E:\AAVA\testing\Salesloft-POC\frontend\src\components\ComplianceReviewPanel.tsx::ComplianceReviewPanel` (7 edge(s))
- `E:\AAVA\testing\Salesloft-POC\frontend\src\pages\WeeklyRosterPage.tsx::WeeklyRosterPage` (5 edge(s))
- `setItem` (4 edge(s))
- `stringify` (4 edge(s))
- `click` (4 edge(s))
- `E:\AAVA\testing\Salesloft-POC\frontend\src\api\complianceApi.ts::getComplianceResults` (4 edge(s))

### Incoming

- `expect` (39 edge(s))
- `toBeInTheDocument` (30 edge(s))
- `getByText` (24 edge(s))
- `json` (21 edge(s))
- `get` (20 edge(s))
- `use` (15 edge(s))
- `render` (15 edge(s))
- `waitFor` (15 edge(s))
- `getByRole` (10 edge(s))
- `E:\AAVA\testing\Salesloft-POC\frontend\src\tests\app.test.tsx` (8 edge(s))
- `E:\AAVA\testing\Salesloft-POC\frontend\src\components\ComplianceReviewPanel.tsx::ComplianceReviewPanel` (7 edge(s))
- `E:\AAVA\testing\Salesloft-POC\frontend\src\pages\WeeklyRosterPage.tsx::WeeklyRosterPage` (5 edge(s))
- `setItem` (4 edge(s))
- `stringify` (4 edge(s))
- `click` (4 edge(s))
