# tests-it:renders

## Overview

Directory-based community: frontend/src/tests

- **Size**: 15 nodes
- **Cohesion**: 0.0472
- **Dominant Language**: tsx

## Members

| Name | Kind | File | Lines |
|------|------|------|-------|
| describe:ShiftManagementPage@L21 | Test | C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\frontend\src\tests\app.test.tsx | 21-56 |
| beforeEach@L22 | Test | C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\frontend\src\tests\app.test.tsx | 22-24 |
| it:renders shift management page@L26 | Test | C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\frontend\src\tests\app.test.tsx | 26-41 |
| it:shows error when API call fails@L43 | Test | C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\frontend\src\tests\app.test.tsx | 43-55 |
| describe:WeeklyScheduleEditor@L58 | Test | C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\frontend\src\tests\app.test.tsx | 58-110 |
| it:renders weekly schedule grid@L59 | Test | C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\frontend\src\tests\app.test.tsx | 59-88 |
| it:calls onCreateShift when add button clicked@L90 | Test | C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\frontend\src\tests\app.test.tsx | 90-109 |
| describe:ShiftAssignmentForm@L112 | Test | C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\frontend\src\tests\app.test.tsx | 112-178 |
| beforeEach@L113 | Test | C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\frontend\src\tests\app.test.tsx | 113-129 |
| it:renders shift assignment form@L131 | Test | C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\frontend\src\tests\app.test.tsx | 131-147 |
| it:shows validation error when start time is after end time@L149 | Test | C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\frontend\src\tests\app.test.tsx | 149-177 |
| describe:DeleteShiftModal@L180 | Test | C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\frontend\src\tests\app.test.tsx | 180-247 |
| it:renders delete confirmation modal@L195 | Test | C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\frontend\src\tests\app.test.tsx | 195-208 |
| it:calls onConfirm when delete button clicked@L210 | Test | C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\frontend\src\tests\app.test.tsx | 210-227 |
| it:calls onCancel when cancel button clicked@L229 | Test | C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\frontend\src\tests\app.test.tsx | 229-246 |

## Execution Flows

No execution flows pass through this community.

## Dependencies

### Outgoing

- `expect` (17 edge(s))
- `fn` (14 edge(s))
- `toBeInTheDocument` (14 edge(s))
- `getByText` (13 edge(s))
- `render` (9 edge(s))
- `getByLabelText` (6 edge(s))
- `setup` (4 edge(s))
- `click` (4 edge(s))
- `waitFor` (4 edge(s))
- `mocked` (3 edge(s))
- `C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\frontend\src\components\DeleteShiftModal.tsx::DeleteShiftModal` (3 edge(s))
- `mockResolvedValue` (2 edge(s))
- `toHaveBeenCalled` (2 edge(s))
- `C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\frontend\src\components\WeeklyScheduleEditor.tsx::WeeklyScheduleEditor` (2 edge(s))
- `C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\frontend\src\components\ShiftAssignmentForm.tsx::ShiftAssignmentForm` (2 edge(s))

### Incoming

- `expect` (17 edge(s))
- `fn` (14 edge(s))
- `toBeInTheDocument` (14 edge(s))
- `getByText` (13 edge(s))
- `render` (9 edge(s))
- `getByLabelText` (6 edge(s))
- `C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\frontend\src\tests\app.test.tsx` (4 edge(s))
- `setup` (4 edge(s))
- `click` (4 edge(s))
- `waitFor` (4 edge(s))
- `mocked` (3 edge(s))
- `C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\frontend\src\components\DeleteShiftModal.tsx::DeleteShiftModal` (3 edge(s))
- `mockResolvedValue` (2 edge(s))
- `toHaveBeenCalled` (2 edge(s))
- `C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\frontend\src\components\WeeklyScheduleEditor.tsx::WeeklyScheduleEditor` (2 edge(s))
