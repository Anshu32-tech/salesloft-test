# roster-generation-roster

## Overview

Directory-based community: agents/roster_generation

- **Size**: 19 nodes
- **Cohesion**: 0.0538
- **Dominant Language**: python

## Members

| Name | Kind | File | Lines |
|------|------|------|-------|
| ProposedShift | Class | E:\AAVA\testing\Salesloft-POC\agents\roster_generation\nodes.py | 16-21 |
| RosterPlanOutput | Class | E:\AAVA\testing\Salesloft-POC\agents\roster_generation\nodes.py | 24-26 |
| validate_inputs_node | Function | E:\AAVA\testing\Salesloft-POC\agents\roster_generation\nodes.py | 29-127 |
| check_staff | Function | E:\AAVA\testing\Salesloft-POC\agents\roster_generation\nodes.py | 84-94 |
| _build_roster_prompt | Function | E:\AAVA\testing\Salesloft-POC\agents\roster_generation\nodes.py | 130-163 |
| generate_roster_node | Function | E:\AAVA\testing\Salesloft-POC\agents\roster_generation\nodes.py | 166-204 |
| check_compliance_node | Function | E:\AAVA\testing\Salesloft-POC\agents\roster_generation\nodes.py | 207-297 |
| optimize_coverage_node | Function | E:\AAVA\testing\Salesloft-POC\agents\roster_generation\nodes.py | 300-351 |
| format_response_node | Function | E:\AAVA\testing\Salesloft-POC\agents\roster_generation\nodes.py | 354-406 |
| RosterGenerationState | Class | E:\AAVA\testing\Salesloft-POC\agents\roster_generation\state.py | 3-16 |
| check_shift_overlap | Function | E:\AAVA\testing\Salesloft-POC\agents\roster_generation\tools.py | 9-28 |
| validate_holiday_availability | Function | E:\AAVA\testing\Salesloft-POC\agents\roster_generation\tools.py | 30-46 |
| validate_labor_law_constraints | Function | E:\AAVA\testing\Salesloft-POC\agents\roster_generation\tools.py | 48-105 |
| fetch_staff_data | Function | E:\AAVA\testing\Salesloft-POC\agents\roster_generation\tools.py | 107-121 |
| fetch_facility_data | Function | E:\AAVA\testing\Salesloft-POC\agents\roster_generation\tools.py | 123-137 |
| should_continue_after_validation | Function | E:\AAVA\testing\Salesloft-POC\agents\roster_generation\workflow.py | 14-18 |
| should_continue_after_generation | Function | E:\AAVA\testing\Salesloft-POC\agents\roster_generation\workflow.py | 20-24 |
| should_continue_after_compliance | Function | E:\AAVA\testing\Salesloft-POC\agents\roster_generation\workflow.py | 26-30 |
| create_roster_generation_workflow | Function | E:\AAVA\testing\Salesloft-POC\agents\roster_generation\workflow.py | 32-81 |

## Execution Flows

- **lifespan** (criticality: 0.51, depth: 3)

## Dependencies

### Outgoing

- `get` (30 edge(s))
- `fromisoformat` (17 edge(s))
- `len` (15 edge(s))
- `E:\AAVA\testing\Salesloft-POC\agents\observability.py::StructuredLogger.info` (10 edge(s))
- `append` (10 edge(s))
- `date` (9 edge(s))
- `E:\AAVA\testing\Salesloft-POC\agents\observability.py::StructuredLogger.error` (7 edge(s))
- `getenv` (7 edge(s))
- `str` (6 edge(s))
- `error` (6 edge(s))
- `add_node` (5 edge(s))
- `total_seconds` (4 edge(s))
- `items` (4 edge(s))
- `sorted` (4 edge(s))
- `range` (4 edge(s))

### Incoming

- `E:\AAVA\testing\Salesloft-POC\agents\roster_generation\nodes.py` (9 edge(s))
- `E:\AAVA\testing\Salesloft-POC\agents\roster_generation\tools.py` (5 edge(s))
- `E:\AAVA\testing\Salesloft-POC\agents\roster_generation\workflow.py` (4 edge(s))
- `E:\AAVA\testing\Salesloft-POC\tests\test_workflow.py::test_check_compliance_valid_passes` (1 edge(s))
- `E:\AAVA\testing\Salesloft-POC\tests\test_workflow.py::test_check_compliance_max_hours_exceeded_fails` (1 edge(s))
- `E:\AAVA\testing\Salesloft-POC\tests\test_workflow.py::test_format_response_creates_holiday_warnings` (1 edge(s))
- `E:\AAVA\testing\Salesloft-POC\tests\test_workflow.py::test_generate_roster_valid_creates_shifts` (1 edge(s))
- `E:\AAVA\testing\Salesloft-POC\tests\test_workflow.py::test_optimize_coverage_generates_suggestions` (1 edge(s))
- `E:\AAVA\testing\Salesloft-POC\tests\test_workflow.py::test_validate_inputs_valid_passes` (1 edge(s))
- `E:\AAVA\testing\Salesloft-POC\tests\test_workflow.py::test_validate_inputs_missing_week_start_date_fails` (1 edge(s))
- `E:\AAVA\testing\Salesloft-POC\tests\test_workflow.py::test_validate_inputs_missing_staff_availability_fails` (1 edge(s))
- `E:\AAVA\testing\Salesloft-POC\agents\roster_generation\state.py` (1 edge(s))
- `E:\AAVA\testing\Salesloft-POC\agents\api.py::lifespan` (1 edge(s))
- `E:\AAVA\testing\Salesloft-POC\tests\test_workflow.py::test_workflow_full_run_completes` (1 edge(s))
- `E:\AAVA\testing\Salesloft-POC\tests\test_workflow.py::test_workflow_validation_failure_stops_early` (1 edge(s))
