# model-id

## Overview

Directory-based community: backend/src/main

- **Size**: 1137 nodes
- **Cohesion**: 0.2340
- **Dominant Language**: java

## Members

| Name | Kind | File | Lines |
|------|------|------|-------|
| VisApplication | Class | E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\VisApplication.java | 6-12 |
| main | Function | E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\VisApplication.java | 9-11 |
| LoggingAspect | Class | E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\app\aspect\LoggingAspect.java | 14-87 |
| logServiceMethods | Function | E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\app\aspect\LoggingAspect.java | 25-59 |
| redactSensitiveArgs | Function | E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\app\aspect\LoggingAspect.java | 61-86 |
| MetricsAspect | Class | E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\app\aspect\MetricsAspect.java | 13-144 |
| MetricsAspect | Function | E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\app\aspect\MetricsAspect.java | 19-21 |
| measureRosterGeneration | Function | E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\app\aspect\MetricsAspect.java | 23-45 |
| measureComplianceValidation | Function | E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\app\aspect\MetricsAspect.java | 47-70 |
| measureOverlapDetection | Function | E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\app\aspect\MetricsAspect.java | 72-95 |
| measureApiLatency | Function | E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\app\aspect\MetricsAspect.java | 97-119 |
| measureExportResponseTime | Function | E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\app\aspect\MetricsAspect.java | 121-143 |
| AgentClient | Class | E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\app\client\AgentClient.java | 16-141 |
| AgentClient | Function | E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\app\client\AgentClient.java | 24-26 |
| callRosterGenerationOrchestration | Function | E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\app\client\AgentClient.java | 28-67 |
| mapOrchestrationResponse | Function | E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\app\client\AgentClient.java | 69-140 |
| LangGraphClient | Class | E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\app\client\LangGraphClient.java | 25-164 |
| LangGraphClient | Function | E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\app\client\LangGraphClient.java | 35-44 |
| invokeAgent | Function | E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\app\client\LangGraphClient.java | 46-150 |
| LangGraphInvocationException | Class | E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\app\client\LangGraphClient.java | 152-163 |
| LangGraphInvocationException | Function | E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\app\client\LangGraphClient.java | 155-158 |
| getCorrelationId | Function | E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\app\client\LangGraphClient.java | 160-162 |
| ObservabilityConfig | Class | E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\app\config\ObservabilityConfig.java | 12-29 |
| correlationIdFilter | Function | E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\app\config\ObservabilityConfig.java | 16-23 |
| timedAspect | Function | E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\app\config\ObservabilityConfig.java | 25-28 |
| HolidayController | Class | E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\app\controller\HolidayController.java | 21-90 |
| createHoliday@PostMapping[0:0] POST /api/reference-data/holidays | Endpoint | E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\app\controller\HolidayController.java | 30-30 |
| createHoliday | Function | E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\app\controller\HolidayController.java | 30-37 |
| updateHoliday@PutMapping[0:0] PUT /api/reference-data/holidays/{id} | Endpoint | E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\app\controller\HolidayController.java | 39-39 |
| updateHoliday | Function | E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\app\controller\HolidayController.java | 39-47 |
| listHolidays@GetMapping[0:0] GET /api/reference-data/holidays | Endpoint | E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\app\controller\HolidayController.java | 49-49 |
| listHolidays | Function | E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\app\controller\HolidayController.java | 49-63 |
| uploadHolidays@PostMapping[0:0] POST /api/reference-data/holidays/upload | Endpoint | E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\app\controller\HolidayController.java | 65-65 |
| uploadHolidays | Function | E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\app\controller\HolidayController.java | 65-75 |
| deleteHoliday@DeleteMapping[0:0] DELETE /api/reference-data/holidays/{id} | Endpoint | E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\app\controller\HolidayController.java | 77-77 |
| deleteHoliday | Function | E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\app\controller\HolidayController.java | 77-89 |
| LaborLawRuleController | Class | E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\app\controller\LaborLawRuleController.java | 19-91 |
| createLaborLawRule@PostMapping[0:0] POST /api/reference-data/labor-law-rules | Endpoint | E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\app\controller\LaborLawRuleController.java | 27-27 |
| createLaborLawRule | Function | E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\app\controller\LaborLawRuleController.java | 27-37 |
| updateLaborLawRule@PutMapping[0:0] PUT /api/reference-data/labor-law-rules/{id} | Endpoint | E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\app\controller\LaborLawRuleController.java | 39-39 |
| updateLaborLawRule | Function | E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\app\controller\LaborLawRuleController.java | 39-50 |
| getLaborLawRules@GetMapping[0:0] GET /api/reference-data/labor-law-rules | Endpoint | E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\app\controller\LaborLawRuleController.java | 52-52 |
| getLaborLawRules | Function | E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\app\controller\LaborLawRuleController.java | 52-66 |
| lookupLaborLawRules@GetMapping[0:0] GET /api/reference-data/labor-law-rules/lookup | Endpoint | E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\app\controller\LaborLawRuleController.java | 68-68 |
| lookupLaborLawRules | Function | E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\app\controller\LaborLawRuleController.java | 68-78 |
| uploadLaborLawRules@PostMapping[0:0] POST /api/reference-data/labor-law-rules/upload | Endpoint | E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\app\controller\LaborLawRuleController.java | 80-80 |
| uploadLaborLawRules | Function | E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\app\controller\LaborLawRuleController.java | 80-90 |
| RosterExportController | Class | E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\app\controller\RosterExportController.java | 18-50 |
| RosterExportController | Function | E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\app\controller\RosterExportController.java | 24-27 |
| exportRoster@PostMapping[0:0] POST /api/rosters/{rosterId}/export | Endpoint | E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\app\controller\RosterExportController.java | 29-29 |

*... and 1074 more members.*

## Execution Flows

- **approveRequest** (criticality: 0.87, depth: 3)
- **rejectRequest** (criticality: 0.86, depth: 3)
- **updateShift** (criticality: 0.85, depth: 2)
- **getMyRequests** (criticality: 0.82, depth: 3)
- **login** (criticality: 0.81, depth: 3)
- **getMyUpcomingShifts** (criticality: 0.81, depth: 3)
- **createShift** (criticality: 0.80, depth: 2)
- **getPendingRequests** (criticality: 0.80, depth: 2)
- **validateSession** (criticality: 0.80, depth: 2)
- **exportRoster** (criticality: 0.78, depth: 3)
- *... and 68 more flows.*

## Dependencies

### Outgoing

- `String` (194 edge(s))
- `info` (132 edge(s))
- `Long` (124 edge(s))
- `now` (105 edge(s))
- `put` (92 edge(s))
- `get` (71 edge(s))
- `warn` (70 edge(s))
- `toString` (67 edge(s))
- `stream` (66 edge(s))
- `build` (66 edge(s))
- `builder` (51 edge(s))
- `orElseThrow` (51 edge(s))
- `collect` (44 edge(s))
- `getMessage` (42 edge(s))
- `format` (42 edge(s))

### Incoming

- `E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\service\OrchestrationStatusTrackerService.java::OrchestrationStatus` (16 edge(s))
- `E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\app\exception\GlobalExceptionHandler.java::ErrorResponse` (13 edge(s))
- `E:\AAVA\testing\Salesloft-POC\backend\src\main\resources\db\migration\V14__create_legacy_singular_tables.sql` (7 edge(s))
- `E:\AAVA\testing\Salesloft-POC\backend\src\main\resources\db\migration\V11__create_remaining_domain_tables.sql` (6 edge(s))
- `E:\AAVA\testing\Salesloft-POC\backend\src\main\resources\db\migration\V9__add_ai_roster_generation_support.sql` (6 edge(s))
- `E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\app\exception\RosterGenerationExceptionHandler.java` (3 edge(s))
- `E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\model\ComplianceResult.java` (3 edge(s))
- `E:\AAVA\testing\Salesloft-POC\backend\src\main\resources\db\migration\V1__create_tables.sql` (3 edge(s))
- `E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\app\client\LangGraphClient.java` (2 edge(s))
- `E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\app\client\LangGraphClient.java::LangGraphInvocationException` (2 edge(s))
- `E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\app\dto\LaborLawRuleUploadResponse.java` (2 edge(s))
- `E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\app\exception\GenerationFailureException.java` (2 edge(s))
- `E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\app\exception\GlobalExceptionHandler.java` (2 edge(s))
- `E:\AAVA\testing\Salesloft-POC\backend\src\test\java\com\vis\AppTest.java::AppTest.deleteByRosterId_existingAssignments_deletesAll` (2 edge(s))
- `E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\service\OrchestrationStatusTrackerService.java` (2 edge(s))
