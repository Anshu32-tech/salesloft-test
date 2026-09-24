# tests-law

## Overview

Directory-based community: frontend/src/tests

- **Size**: 16 nodes
- **Cohesion**: 0.0379
- **Dominant Language**: tsx

## Members

| Name | Kind | File | Lines |
|------|------|------|-------|
| beforeEach@L72 | Test | E:\AAVA\testing\Salesloft-POC\frontend\src\tests\app.test.tsx | 72-74 |
| afterEach@L76 | Test | E:\AAVA\testing\Salesloft-POC\frontend\src\tests\app.test.tsx | 76-78 |
| afterAll@L80 | Test | E:\AAVA\testing\Salesloft-POC\frontend\src\tests\app.test.tsx | 80-82 |
| describe:LaborLawRuleForm@L84 | Test | E:\AAVA\testing\Salesloft-POC\frontend\src\tests\app.test.tsx | 84-146 |
| it:renders labor law rule form without crashing@L85 | Test | E:\AAVA\testing\Salesloft-POC\frontend\src\tests\app.test.tsx | 85-96 |
| it:submits form with valid data@L98 | Test | E:\AAVA\testing\Salesloft-POC\frontend\src\tests\app.test.tsx | 98-124 |
| it:shows validation errors when required fields are missing@L126 | Test | E:\AAVA\testing\Salesloft-POC\frontend\src\tests\app.test.tsx | 126-145 |
| describe:LaborLawRuleTable@L148 | Test | E:\AAVA\testing\Salesloft-POC\frontend\src\tests\app.test.tsx | 148-205 |
| it:renders labor law rule table with data@L149 | Test | E:\AAVA\testing\Salesloft-POC\frontend\src\tests\app.test.tsx | 149-171 |
| it:calls onEdit when edit button is clicked@L173 | Test | E:\AAVA\testing\Salesloft-POC\frontend\src\tests\app.test.tsx | 173-196 |
| it:shows empty state when no rules are present@L198 | Test | E:\AAVA\testing\Salesloft-POC\frontend\src\tests\app.test.tsx | 198-204 |
| describe:laborLawRuleApi@L207 | Test | E:\AAVA\testing\Salesloft-POC\frontend\src\tests\app.test.tsx | 207-249 |
| it:createLaborLawRule returns expected data on success@L208 | Test | E:\AAVA\testing\Salesloft-POC\frontend\src\tests\app.test.tsx | 208-223 |
| it:getLaborLawRules returns paginated data@L225 | Test | E:\AAVA\testing\Salesloft-POC\frontend\src\tests\app.test.tsx | 225-231 |
| it:lookupLaborLawRules returns effective rules@L233 | Test | E:\AAVA\testing\Salesloft-POC\frontend\src\tests\app.test.tsx | 233-238 |
| it:handles API error gracefully@L240 | Test | E:\AAVA\testing\Salesloft-POC\frontend\src\tests\app.test.tsx | 240-248 |

## Execution Flows

No execution flows pass through this community.

## Dependencies

### Outgoing

- `expect` (27 edge(s))
- `toBeInTheDocument` (15 edge(s))
- `getByLabelText` (10 edge(s))
- `getByText` (10 edge(s))
- `fn` (9 edge(s))
- `render` (6 edge(s))
- `toBe` (6 edge(s))
- `type` (5 edge(s))
- `setup` (3 edge(s))
- `E:\AAVA\testing\Salesloft-POC\frontend\src\components\LaborLawRuleTable.tsx::LaborLawRuleTable` (3 edge(s))
- `getByRole` (3 edge(s))
- `click` (3 edge(s))
- `E:\AAVA\testing\Salesloft-POC\frontend\src\components\LaborLawRuleForm.tsx::LaborLawRuleForm` (3 edge(s))
- `toHaveBeenCalledWith` (2 edge(s))
- `E:\AAVA\testing\Salesloft-POC\frontend\src\api\laborLawRuleApi.ts::getLaborLawRules` (2 edge(s))

### Incoming

- `expect` (27 edge(s))
- `toBeInTheDocument` (15 edge(s))
- `getByLabelText` (10 edge(s))
- `getByText` (10 edge(s))
- `fn` (9 edge(s))
- `E:\AAVA\testing\Salesloft-POC\frontend\src\tests\app.test.tsx` (6 edge(s))
- `render` (6 edge(s))
- `toBe` (6 edge(s))
- `type` (5 edge(s))
- `setup` (3 edge(s))
- `E:\AAVA\testing\Salesloft-POC\frontend\src\components\LaborLawRuleTable.tsx::LaborLawRuleTable` (3 edge(s))
- `getByRole` (3 edge(s))
- `click` (3 edge(s))
- `E:\AAVA\testing\Salesloft-POC\frontend\src\components\LaborLawRuleForm.tsx::LaborLawRuleForm` (3 edge(s))
- `toHaveBeenCalledWith` (2 edge(s))
