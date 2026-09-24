# tests-agent

## Overview

Directory-based community: tests

- **Size**: 6 nodes
- **Cohesion**: 0.0000
- **Dominant Language**: python

## Members

| Name | Kind | File | Lines |
|------|------|------|-------|
| test_roster_planning_agent_valid_passes | Test | C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\tests\test_workflow.py | 6-39 |
| test_roster_planning_agent_invalid_returns_error | Test | C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\tests\test_workflow.py | 41-65 |
| test_compliance_optimization_agent_valid_passes | Test | C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\tests\test_workflow.py | 67-103 |
| test_compliance_optimization_agent_invalid_returns_error | Test | C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\tests\test_workflow.py | 105-129 |
| test_workflow_full_run_completes | Test | C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\tests\test_workflow.py | 131-161 |
| test_workflow_full_run_invalid_input | Test | C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\tests\test_workflow.py | 163-187 |

## Execution Flows

No execution flows pass through this community.

## Dependencies

### Outgoing

- `C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\agents\nodes.py::compliance_optimization_agent_node` (2 edge(s))
- `C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\agents\nodes.py::roster_planning_agent_node` (2 edge(s))
- `invoke` (2 edge(s))

### Incoming

- `C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\tests\test_workflow.py` (6 edge(s))
- `C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\agents\nodes.py::compliance_optimization_agent_node` (2 edge(s))
- `C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\agents\nodes.py::roster_planning_agent_node` (2 edge(s))
- `invoke` (2 edge(s))
