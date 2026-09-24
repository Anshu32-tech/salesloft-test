# agents-correlation

## Overview

Directory-based community: agents

- **Size**: 29 nodes
- **Cohesion**: 0.3353
- **Dominant Language**: python

## Members

| Name | Kind | File | Lines |
|------|------|------|-------|
| lifespan | Function | E:\AAVA\testing\Salesloft-POC\agents\api.py | 21-29 |
| LangGraphAgentRequest | Class | E:\AAVA\testing\Salesloft-POC\agents\api.py | 33-34 |
| LangGraphAgentResponse | Class | E:\AAVA\testing\Salesloft-POC\agents\api.py | 36-38 |
| generate_roster | Function | E:\AAVA\testing\Salesloft-POC\agents\api.py | 41-158 |
| health_check | Function | E:\AAVA\testing\Salesloft-POC\agents\api.py | 161-162 |
| global_exception_handler | Function | E:\AAVA\testing\Salesloft-POC\agents\api.py | 165-170 |
| CorrelationIdContext | Class | E:\AAVA\testing\Salesloft-POC\agents\observability.py | 12-29 |
| set_correlation_id | Function | E:\AAVA\testing\Salesloft-POC\agents\observability.py | 16-17 |
| get_correlation_id | Function | E:\AAVA\testing\Salesloft-POC\agents\observability.py | 20-21 |
| clear | Function | E:\AAVA\testing\Salesloft-POC\agents\observability.py | 24-25 |
| generate_correlation_id | Function | E:\AAVA\testing\Salesloft-POC\agents\observability.py | 28-29 |
| extract_correlation_id_from_headers | Function | E:\AAVA\testing\Salesloft-POC\agents\observability.py | 32-37 |
| _DefaultCorrelationIdFilter | Class | E:\AAVA\testing\Salesloft-POC\agents\observability.py | 40-47 |
| filter | Function | E:\AAVA\testing\Salesloft-POC\agents\observability.py | 44-47 |
| setup_structured_logging | Function | E:\AAVA\testing\Salesloft-POC\agents\observability.py | 50-63 |
| StructuredLogger | Class | E:\AAVA\testing\Salesloft-POC\agents\observability.py | 66-103 |
| __init__ | Function | E:\AAVA\testing\Salesloft-POC\agents\observability.py | 67-68 |
| _log | Function | E:\AAVA\testing\Salesloft-POC\agents\observability.py | 70-91 |
| info | Function | E:\AAVA\testing\Salesloft-POC\agents\observability.py | 93-94 |
| warning | Function | E:\AAVA\testing\Salesloft-POC\agents\observability.py | 96-97 |
| error | Function | E:\AAVA\testing\Salesloft-POC\agents\observability.py | 99-100 |
| debug | Function | E:\AAVA\testing\Salesloft-POC\agents\observability.py | 102-103 |
| log_workflow_start | Function | E:\AAVA\testing\Salesloft-POC\agents\observability.py | 106-114 |
| log_workflow_end | Function | E:\AAVA\testing\Salesloft-POC\agents\observability.py | 117-127 |
| log_node_transition | Function | E:\AAVA\testing\Salesloft-POC\agents\observability.py | 130-144 |
| log_workflow_error | Function | E:\AAVA\testing\Salesloft-POC\agents\observability.py | 147-159 |
| log_llm_call | Function | E:\AAVA\testing\Salesloft-POC\agents\observability.py | 162-174 |
| propagate_correlation_id_to_backend | Function | E:\AAVA\testing\Salesloft-POC\agents\observability.py | 177-181 |
| redact_sensitive_data | Function | E:\AAVA\testing\Salesloft-POC\agents\observability.py | 184-196 |

## Execution Flows

- **lifespan** (criticality: 0.51, depth: 3)
- **generate_roster** (criticality: 0.46, depth: 3)
- **global_exception_handler** (criticality: 0.46, depth: 3)
- **log_node_transition** (criticality: 0.38, depth: 3)
- **log_workflow_error** (criticality: 0.38, depth: 3)
- **setup_structured_logging** (criticality: 0.36, depth: 1)
- **log_workflow_start** (criticality: 0.34, depth: 3)
- **log_workflow_end** (criticality: 0.34, depth: 3)
- **log_llm_call** (criticality: 0.34, depth: 3)
- **filter** (criticality: 0.20, depth: 1)

## Dependencies

### Outgoing

- `get` (23 edge(s))
- `append` (4 edge(s))
- `isoformat` (4 edge(s))
- `HTTPException` (3 edge(s))
- `str` (3 edge(s))
- `isinstance` (3 edge(s))
- `BaseModel` (2 edge(s))
- `now` (2 edge(s))
- `fromisoformat` (2 edge(s))
- `time` (2 edge(s))
- `getLogger` (2 edge(s))
- `update` (2 edge(s))
- `dict` (1 edge(s))
- `E:\AAVA\testing\Salesloft-POC\agents\api.py::LangGraphAgentRequest.model_dump` (1 edge(s))
- `ainvoke` (1 edge(s))

### Incoming

- `E:\AAVA\testing\Salesloft-POC\agents\observability.py` (12 edge(s))
- `E:\AAVA\testing\Salesloft-POC\agents\api.py` (6 edge(s))
- `E:\AAVA\testing\Salesloft-POC\agents\roster_generation\nodes.py::validate_inputs_node` (6 edge(s))
- `E:\AAVA\testing\Salesloft-POC\agents\roster_generation\nodes.py::generate_roster_node` (3 edge(s))
- `E:\AAVA\testing\Salesloft-POC\agents\roster_generation\nodes.py::check_compliance_node` (3 edge(s))
- `E:\AAVA\testing\Salesloft-POC\agents\roster_generation\nodes.py::optimize_coverage_node` (3 edge(s))
- `E:\AAVA\testing\Salesloft-POC\agents\roster_generation\nodes.py::format_response_node` (3 edge(s))
- `E:\AAVA\testing\Salesloft-POC\agents\main.py` (2 edge(s))
