# agents-agent

## Overview

Directory-based community: agents

- **Size**: 17 nodes
- **Cohesion**: 0.0550
- **Dominant Language**: python

## Members

| Name | Kind | File | Lines |
|------|------|------|-------|
| AgentExecutionRequest | Class | C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\agents\api.py | 14-15 |
| AgentExecutionResponse | Class | C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\agents\api.py | 17-19 |
| health_check | Function | C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\agents\api.py | 22-23 |
| execute_roster_generation | Function | C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\agents\api.py | 26-69 |
| execute_agent_by_name | Function | C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\agents\api.py | 72-76 |
| roster_planning_agent_node | Function | C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\agents\nodes.py | 8-73 |
| compliance_optimization_agent_node | Function | C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\agents\nodes.py | 75-145 |
| StaffMember | Class | C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\agents\state.py | 4-10 |
| ShiftTemplate | Class | C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\agents\state.py | 12-18 |
| LaborLawRule | Class | C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\agents\state.py | 20-24 |
| Holiday | Class | C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\agents\state.py | 26-29 |
| Assignment | Class | C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\agents\state.py | 31-36 |
| UnfilledShift | Class | C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\agents\state.py | 38-41 |
| Conflict | Class | C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\agents\state.py | 43-46 |
| ComplianceRisk | Class | C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\agents\state.py | 48-52 |
| AgentState | Class | C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\agents\state.py | 54-72 |
| create_roster_generation_workflow | Function | C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\agents\workflow.py | 6-19 |

## Execution Flows

- **execute_agent_by_name** (criticality: 0.54, depth: 2)
- **execute_roster_generation** (criticality: 0.48, depth: 1)

## Dependencies

### Outgoing

- `get` (20 edge(s))
- `dumps` (11 edge(s))
- `TypedDict` (9 edge(s))
- `str` (4 edge(s))
- `getenv` (4 edge(s))
- `invoke` (3 edge(s))
- `BaseModel` (2 edge(s))
- `HTTPException` (2 edge(s))
- `info` (2 edge(s))
- `error` (2 edge(s))
- `ChatOpenAI` (2 edge(s))
- `SystemMessage` (2 edge(s))
- `HumanMessage` (2 edge(s))
- `loads` (2 edge(s))
- `len` (2 edge(s))

### Incoming

- `C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\agents\state.py` (9 edge(s))
- `C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\agents\api.py` (5 edge(s))
- `C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\agents\nodes.py` (2 edge(s))
- `C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\agents\workflow.py` (2 edge(s))
- `C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\tests\test_workflow.py::test_compliance_optimization_agent_valid_passes` (1 edge(s))
- `C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\tests\test_workflow.py::test_compliance_optimization_agent_invalid_returns_error` (1 edge(s))
- `C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\tests\test_workflow.py::test_roster_planning_agent_valid_passes` (1 edge(s))
- `C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\tests\test_workflow.py::test_roster_planning_agent_invalid_returns_error` (1 edge(s))
