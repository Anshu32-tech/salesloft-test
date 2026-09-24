# roster-generation-node

## Overview

Directory-based community: agents/roster_generation

- **Size**: 15 nodes
- **Cohesion**: 0.0398
- **Dominant Language**: python

## Members

| Name | Kind | File | Lines |
|------|------|------|-------|
| validate_inputs_node | Function | D:\Vista-POC\Salesloft-POC\agents\roster_generation\nodes.py | 10-85 |
| generate_roster_node | Function | D:\Vista-POC\Salesloft-POC\agents\roster_generation\nodes.py | 87-161 |
| check_compliance_node | Function | D:\Vista-POC\Salesloft-POC\agents\roster_generation\nodes.py | 163-253 |
| optimize_coverage_node | Function | D:\Vista-POC\Salesloft-POC\agents\roster_generation\nodes.py | 255-306 |
| format_response_node | Function | D:\Vista-POC\Salesloft-POC\agents\roster_generation\nodes.py | 308-360 |
| RosterGenerationState | Class | D:\Vista-POC\Salesloft-POC\agents\roster_generation\state.py | 3-16 |
| check_shift_overlap | Function | D:\Vista-POC\Salesloft-POC\agents\roster_generation\tools.py | 10-29 |
| validate_holiday_availability | Function | D:\Vista-POC\Salesloft-POC\agents\roster_generation\tools.py | 31-47 |
| validate_labor_law_constraints | Function | D:\Vista-POC\Salesloft-POC\agents\roster_generation\tools.py | 49-106 |
| fetch_staff_data | Function | D:\Vista-POC\Salesloft-POC\agents\roster_generation\tools.py | 108-124 |
| fetch_facility_data | Function | D:\Vista-POC\Salesloft-POC\agents\roster_generation\tools.py | 126-142 |
| should_continue_after_validation | Function | D:\Vista-POC\Salesloft-POC\agents\roster_generation\workflow.py | 15-19 |
| should_continue_after_generation | Function | D:\Vista-POC\Salesloft-POC\agents\roster_generation\workflow.py | 21-25 |
| should_continue_after_compliance | Function | D:\Vista-POC\Salesloft-POC\agents\roster_generation\workflow.py | 27-31 |
| create_roster_generation_workflow | Function | D:\Vista-POC\Salesloft-POC\agents\roster_generation\workflow.py | 33-82 |

## Execution Flows

- **startup_event** (criticality: 0.43, depth: 1)

## Dependencies

### Outgoing

- `get` (35 edge(s))
- `fromisoformat` (21 edge(s))
- `date` (16 edge(s))
- `len` (16 edge(s))
- `info` (11 edge(s))
- `append` (11 edge(s))
- `error` (11 edge(s))
- `range` (6 edge(s))
- `str` (6 edge(s))
- `add_node` (5 edge(s))
- `total_seconds` (4 edge(s))
- `items` (4 edge(s))
- `sorted` (4 edge(s))
- `warning` (4 edge(s))
- `replace` (3 edge(s))

### Incoming

- `D:\Vista-POC\Salesloft-POC\agents\roster_generation\nodes.py` (5 edge(s))
- `D:\Vista-POC\Salesloft-POC\agents\roster_generation\tools.py` (5 edge(s))
- `D:\Vista-POC\Salesloft-POC\agents\roster_generation\workflow.py` (4 edge(s))
- `D:\Vista-POC\Salesloft-POC\tests\test_workflow.py::test_check_compliance_valid_passes` (1 edge(s))
- `D:\Vista-POC\Salesloft-POC\tests\test_workflow.py::test_check_compliance_max_hours_exceeded_fails` (1 edge(s))
- `D:\Vista-POC\Salesloft-POC\tests\test_workflow.py::test_format_response_creates_holiday_warnings` (1 edge(s))
- `D:\Vista-POC\Salesloft-POC\tests\test_workflow.py::test_generate_roster_valid_creates_shifts` (1 edge(s))
- `D:\Vista-POC\Salesloft-POC\tests\test_workflow.py::test_optimize_coverage_generates_suggestions` (1 edge(s))
- `D:\Vista-POC\Salesloft-POC\tests\test_workflow.py::test_validate_inputs_valid_passes` (1 edge(s))
- `D:\Vista-POC\Salesloft-POC\tests\test_workflow.py::test_validate_inputs_missing_week_start_date_fails` (1 edge(s))
- `D:\Vista-POC\Salesloft-POC\tests\test_workflow.py::test_validate_inputs_missing_staff_availability_fails` (1 edge(s))
- `D:\Vista-POC\Salesloft-POC\agents\roster_generation\state.py` (1 edge(s))
- `D:\Vista-POC\Salesloft-POC\agents\api.py::startup_event` (1 edge(s))
- `D:\Vista-POC\Salesloft-POC\tests\test_workflow.py::test_workflow_full_run_completes` (1 edge(s))
- `D:\Vista-POC\Salesloft-POC\tests\test_workflow.py::test_workflow_validation_failure_stops_early` (1 edge(s))
