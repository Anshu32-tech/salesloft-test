# tests-validate

## Overview

Directory-based community: tests

- **Size**: 10 nodes
- **Cohesion**: 0.0000
- **Dominant Language**: python

## Members

| Name | Kind | File | Lines |
|------|------|------|-------|
| test_validate_inputs_valid_passes | Test | E:\AAVA\testing\Salesloft-POC\tests\test_workflow.py | 13-44 |
| test_validate_inputs_missing_week_start_date_fails | Test | E:\AAVA\testing\Salesloft-POC\tests\test_workflow.py | 46-67 |
| test_validate_inputs_missing_staff_availability_fails | Test | E:\AAVA\testing\Salesloft-POC\tests\test_workflow.py | 69-90 |
| test_generate_roster_valid_creates_shifts | Test | E:\AAVA\testing\Salesloft-POC\tests\test_workflow.py | 92-123 |
| test_check_compliance_valid_passes | Test | E:\AAVA\testing\Salesloft-POC\tests\test_workflow.py | 125-157 |
| test_check_compliance_max_hours_exceeded_fails | Test | E:\AAVA\testing\Salesloft-POC\tests\test_workflow.py | 159-214 |
| test_optimize_coverage_generates_suggestions | Test | E:\AAVA\testing\Salesloft-POC\tests\test_workflow.py | 216-244 |
| test_format_response_creates_holiday_warnings | Test | E:\AAVA\testing\Salesloft-POC\tests\test_workflow.py | 246-277 |
| test_workflow_full_run_completes | Test | E:\AAVA\testing\Salesloft-POC\tests\test_workflow.py | 279-311 |
| test_workflow_validation_failure_stops_early | Test | E:\AAVA\testing\Salesloft-POC\tests\test_workflow.py | 313-336 |

## Execution Flows

No execution flows pass through this community.

## Dependencies

### Outgoing

- `len` (3 edge(s))
- `E:\AAVA\testing\Salesloft-POC\agents\roster_generation\nodes.py::validate_inputs_node` (3 edge(s))
- `E:\AAVA\testing\Salesloft-POC\agents\roster_generation\nodes.py::check_compliance_node` (2 edge(s))
- `E:\AAVA\testing\Salesloft-POC\agents\roster_generation\workflow.py::create_roster_generation_workflow` (2 edge(s))
- `invoke` (2 edge(s))
- `any` (1 edge(s))
- `E:\AAVA\testing\Salesloft-POC\agents\roster_generation\nodes.py::format_response_node` (1 edge(s))
- `E:\AAVA\testing\Salesloft-POC\agents\roster_generation\nodes.py::generate_roster_node` (1 edge(s))
- `E:\AAVA\testing\Salesloft-POC\agents\roster_generation\nodes.py::optimize_coverage_node` (1 edge(s))

### Incoming

- `E:\AAVA\testing\Salesloft-POC\tests\test_workflow.py` (10 edge(s))
- `len` (3 edge(s))
- `E:\AAVA\testing\Salesloft-POC\agents\roster_generation\nodes.py::validate_inputs_node` (3 edge(s))
- `E:\AAVA\testing\Salesloft-POC\agents\roster_generation\nodes.py::check_compliance_node` (2 edge(s))
- `E:\AAVA\testing\Salesloft-POC\agents\roster_generation\workflow.py::create_roster_generation_workflow` (2 edge(s))
- `invoke` (2 edge(s))
- `any` (1 edge(s))
- `E:\AAVA\testing\Salesloft-POC\agents\roster_generation\nodes.py::format_response_node` (1 edge(s))
- `E:\AAVA\testing\Salesloft-POC\agents\roster_generation\nodes.py::generate_roster_node` (1 edge(s))
- `E:\AAVA\testing\Salesloft-POC\agents\roster_generation\nodes.py::optimize_coverage_node` (1 edge(s))
