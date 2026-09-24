# tests-test:renders

## Overview

Directory-based community: frontend/src/tests

- **Size**: 17 nodes
- **Cohesion**: 0.0498
- **Dominant Language**: tsx

## Members

| Name | Kind | File | Lines |
|------|------|------|-------|
| beforeAll@L42 | Test | E:\AAVA\testing\Salesloft-POC\frontend\src\tests\app.test.tsx | 42-42 |
| afterEach@L43 | Test | E:\AAVA\testing\Salesloft-POC\frontend\src\tests\app.test.tsx | 43-43 |
| afterAll@L44 | Test | E:\AAVA\testing\Salesloft-POC\frontend\src\tests\app.test.tsx | 44-44 |
| describe:RosterGenerateButton@L46 | Test | E:\AAVA\testing\Salesloft-POC\frontend\src\tests\app.test.tsx | 46-140 |
| test:renders generate draft button@L47 | Test | E:\AAVA\testing\Salesloft-POC\frontend\src\tests\app.test.tsx | 47-63 |
| test:triggers generation on button click@L65 | Test | E:\AAVA\testing\Salesloft-POC\frontend\src\tests\app.test.tsx | 65-85 |
| test:shows loading spinner during generation@L87 | Test | E:\AAVA\testing\Salesloft-POC\frontend\src\tests\app.test.tsx | 87-109 |
| test:handles API error correctly@L111 | Test | E:\AAVA\testing\Salesloft-POC\frontend\src\tests\app.test.tsx | 111-139 |
| describe:AiSuggestionSummaryPanel@L142 | Test | E:\AAVA\testing\Salesloft-POC\frontend\src\tests\app.test.tsx | 142-167 |
| test:renders AI suggestion summary@L143 | Test | E:\AAVA\testing\Salesloft-POC\frontend\src\tests\app.test.tsx | 143-155 |
| test:renders without optional fields@L157 | Test | E:\AAVA\testing\Salesloft-POC\frontend\src\tests\app.test.tsx | 157-166 |
| describe:WarningIssuePanel@L169 | Test | E:\AAVA\testing\Salesloft-POC\frontend\src\tests\app.test.tsx | 169-191 |
| test:renders warnings list@L170 | Test | E:\AAVA\testing\Salesloft-POC\frontend\src\tests\app.test.tsx | 170-185 |
| test:does not render when warnings array is empty@L187 | Test | E:\AAVA\testing\Salesloft-POC\frontend\src\tests\app.test.tsx | 187-190 |
| describe:UnfilledShiftIndicator@L193 | Test | E:\AAVA\testing\Salesloft-POC\frontend\src\tests\app.test.tsx | 193-216 |
| test:renders unfilled shifts@L194 | Test | E:\AAVA\testing\Salesloft-POC\frontend\src\tests\app.test.tsx | 194-210 |
| test:does not render when unfilled shifts array is empty@L212 | Test | E:\AAVA\testing\Salesloft-POC\frontend\src\tests\app.test.tsx | 212-215 |

## Execution Flows

No execution flows pass through this community.

## Dependencies

### Outgoing

- `expect` (15 edge(s))
- `fn` (12 edge(s))
- `toBeInTheDocument` (11 edge(s))
- `render` (10 edge(s))
- `getByText` (9 edge(s))
- `E:\AAVA\testing\Salesloft-POC\frontend\src\components\RosterGenerateButton.tsx::RosterGenerateButton` (4 edge(s))
- `getByRole` (4 edge(s))
- `setup` (3 edge(s))
- `click` (3 edge(s))
- `E:\AAVA\testing\Salesloft-POC\frontend\src\components\UnfilledShiftIndicator.tsx::UnfilledShiftIndicator` (2 edge(s))
- `toBeNull` (2 edge(s))
- `E:\AAVA\testing\Salesloft-POC\frontend\src\components\WarningIssuePanel.tsx::WarningIssuePanel` (2 edge(s))
- `waitFor` (2 edge(s))
- `toHaveBeenCalled` (2 edge(s))
- `E:\AAVA\testing\Salesloft-POC\frontend\src\components\AiSuggestionSummaryPanel.tsx::AiSuggestionSummaryPanel` (2 edge(s))

### Incoming

- `expect` (15 edge(s))
- `fn` (12 edge(s))
- `toBeInTheDocument` (11 edge(s))
- `render` (10 edge(s))
- `getByText` (9 edge(s))
- `E:\AAVA\testing\Salesloft-POC\frontend\src\tests\app.test.tsx` (7 edge(s))
- `E:\AAVA\testing\Salesloft-POC\frontend\src\components\RosterGenerateButton.tsx::RosterGenerateButton` (4 edge(s))
- `getByRole` (4 edge(s))
- `setup` (3 edge(s))
- `click` (3 edge(s))
- `E:\AAVA\testing\Salesloft-POC\frontend\src\components\UnfilledShiftIndicator.tsx::UnfilledShiftIndicator` (2 edge(s))
- `toBeNull` (2 edge(s))
- `E:\AAVA\testing\Salesloft-POC\frontend\src\components\WarningIssuePanel.tsx::WarningIssuePanel` (2 edge(s))
- `waitFor` (2 edge(s))
- `toHaveBeenCalled` (2 edge(s))
