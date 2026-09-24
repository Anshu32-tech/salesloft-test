# controller-shift

## Overview

Directory-based community: backend/src/main/java/com/vis/controller

- **Size**: 45 nodes
- **Cohesion**: 0.2065
- **Dominant Language**: java

## Members

| Name | Kind | File | Lines |
|------|------|------|-------|
| AuthController | Class | C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\backend\src\main\java\com\vis\controller\AuthController.java | 14-39 |
| login@PostMapping[0:0] POST /api/v1/auth/login | Endpoint | C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\backend\src\main\java\com\vis\controller\AuthController.java | 22-22 |
| login | Function | C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\backend\src\main\java\com\vis\controller\AuthController.java | 22-38 |
| RosterController | Class | C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\backend\src\main\java\com\vis\controller\RosterController.java | 15-86 |
| getRosterByWeek@GetMapping[0:0] GET /api/v1/rosters/week | Endpoint | C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\backend\src\main\java\com\vis\controller\RosterController.java | 24-24 |
| getRosterByWeek | Function | C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\backend\src\main\java\com\vis\controller\RosterController.java | 24-38 |
| saveDraftRoster@PostMapping[0:0] POST /api/v1/rosters/draft/save | Endpoint | C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\backend\src\main\java\com\vis\controller\RosterController.java | 40-40 |
| saveDraftRoster | Function | C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\backend\src\main\java\com\vis\controller\RosterController.java | 40-54 |
| getRosterStatus@GetMapping[0:0] GET /api/v1/rosters/{rosterId}/status | Endpoint | C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\backend\src\main\java\com\vis\controller\RosterController.java | 56-56 |
| getRosterStatus | Function | C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\backend\src\main\java\com\vis\controller\RosterController.java | 56-69 |
| publishRoster@PostMapping[0:0] POST /api/v1/rosters/{rosterId}/publish | Endpoint | C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\backend\src\main\java\com\vis\controller\RosterController.java | 71-71 |
| publishRoster | Function | C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\backend\src\main\java\com\vis\controller\RosterController.java | 71-85 |
| ScheduleController | Class | C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\backend\src\main\java\com\vis\controller\ScheduleController.java | 13-39 |
| getMySchedule@GetMapping[0:0] GET /api/v1/schedule/me | Endpoint | C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\backend\src\main\java\com\vis\controller\ScheduleController.java | 22-22 |
| getMySchedule | Function | C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\backend\src\main\java\com\vis\controller\ScheduleController.java | 22-38 |
| SessionController | Class | C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\backend\src\main\java\com\vis\controller\SessionController.java | 13-53 |
| logout@PostMapping[0:0] POST /api/v1/auth/logout | Endpoint | C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\backend\src\main\java\com\vis\controller\SessionController.java | 21-21 |
| logout | Function | C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\backend\src\main\java\com\vis\controller\SessionController.java | 21-35 |
| validateSession@GetMapping[0:0] GET /api/v1/auth/me | Endpoint | C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\backend\src\main\java\com\vis\controller\SessionController.java | 37-37 |
| validateSession | Function | C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\backend\src\main\java\com\vis\controller\SessionController.java | 37-52 |
| ShiftController | Class | C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\backend\src\main\java\com\vis\controller\ShiftController.java | 21-105 |
| createShift@PostMapping[0:0] POST /api/v1/shifts | Endpoint | C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\backend\src\main\java\com\vis\controller\ShiftController.java | 30-30 |
| createShift | Function | C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\backend\src\main\java\com\vis\controller\ShiftController.java | 30-42 |
| updateShift@PutMapping[0:0] PUT /api/v1/shifts/{id} | Endpoint | C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\backend\src\main\java\com\vis\controller\ShiftController.java | 44-44 |
| updateShift | Function | C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\backend\src\main\java\com\vis\controller\ShiftController.java | 44-57 |
| deleteShift@DeleteMapping[0:0] DELETE /api/v1/shifts/{id} | Endpoint | C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\backend\src\main\java\com\vis\controller\ShiftController.java | 59-59 |
| deleteShift | Function | C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\backend\src\main\java\com\vis\controller\ShiftController.java | 59-74 |
| listShifts@GetMapping[0:0] GET /api/v1/shifts | Endpoint | C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\backend\src\main\java\com\vis\controller\ShiftController.java | 76-76 |
| listShifts | Function | C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\backend\src\main\java\com\vis\controller\ShiftController.java | 76-90 |
| getShift@GetMapping[0:0] GET /api/v1/shifts/{id} | Endpoint | C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\backend\src\main\java\com\vis\controller\ShiftController.java | 92-92 |
| getShift | Function | C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\backend\src\main\java\com\vis\controller\ShiftController.java | 92-104 |
| ShiftRequestController | Class | C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\backend\src\main\java\com\vis\controller\ShiftRequestController.java | 17-63 |
| getMyShiftRequests@GetMapping[0:0] GET /api/v1/shift-requests/me | Endpoint | C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\backend\src\main\java\com\vis\controller\ShiftRequestController.java | 26-26 |
| getMyShiftRequests | Function | C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\backend\src\main\java\com\vis\controller\ShiftRequestController.java | 26-42 |
| createShiftRequest@PostMapping[0:0] POST /api/v1/shift-requests | Endpoint | C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\backend\src\main\java\com\vis\controller\ShiftRequestController.java | 44-44 |
| createShiftRequest | Function | C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\backend\src\main\java\com\vis\controller\ShiftRequestController.java | 44-62 |
| StaffController | Class | C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\backend\src\main\java\com\vis\controller\StaffController.java | 20-102 |
| createStaff@PostMapping[0:0] POST /api/v1/staff | Endpoint | C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\backend\src\main\java\com\vis\controller\StaffController.java | 29-29 |
| createStaff | Function | C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\backend\src\main\java\com\vis\controller\StaffController.java | 29-43 |
| listStaff@GetMapping[0:0] GET /api/v1/staff | Endpoint | C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\backend\src\main\java\com\vis\controller\StaffController.java | 45-45 |
| listStaff | Function | C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\backend\src\main\java\com\vis\controller\StaffController.java | 45-68 |
| updateStaff@PutMapping[0:0] PUT /api/v1/staff/{id} | Endpoint | C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\backend\src\main\java\com\vis\controller\StaffController.java | 70-70 |
| updateStaff | Function | C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\backend\src\main\java\com\vis\controller\StaffController.java | 70-85 |
| deactivateStaff@DeleteMapping[0:0] DELETE /api/v1/staff/{id} | Endpoint | C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\backend\src\main\java\com\vis\controller\StaffController.java | 87-87 |
| deactivateStaff | Function | C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\backend\src\main\java\com\vis\controller\StaffController.java | 87-101 |

## Execution Flows

- **getMyShiftRequests** (criticality: 0.88, depth: 2)
- **createShiftRequest** (criticality: 0.85, depth: 2)
- **login** (criticality: 0.81, depth: 3)
- **getRosterByWeek** (criticality: 0.81, depth: 3)
- **validateSession** (criticality: 0.80, depth: 2)
- **saveDraftRoster** (criticality: 0.79, depth: 3)
- **getRosterStatus** (criticality: 0.78, depth: 3)
- **publishRoster** (criticality: 0.78, depth: 4)
- **logout** (criticality: 0.77, depth: 2)
- **listStaff** (criticality: 0.75, depth: 3)
- *... and 9 more flows.*

## Dependencies

### Outgoing

- `info` (30 edge(s))
- `ok` (15 edge(s))
- `C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\backend\src\main\java\com\vis\security\SecurityContextHelper.java::SecurityContextHelper.extractUserIdFromToken` (12 edge(s))
- `toString` (10 edge(s))
- `randomUUID` (10 edge(s))
- `SecurityContextHelper` (5 edge(s))
- `C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\backend\src\main\java\com\vis\security\SecurityContextHelper.java::SecurityContextHelper.extractUserUuidFromToken` (4 edge(s))
- `body` (4 edge(s))
- `status` (4 edge(s))
- `C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\backend\src\main\java\com\vis\dto\LoginRequest.java::LoginRequest.getUsername` (2 edge(s))
- `getVersion` (2 edge(s))
- `getRosterId` (2 edge(s))
- `AuthenticationService` (1 edge(s))
- `C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\backend\src\main\java\com\vis\service\AuthenticationService.java::AuthenticationService.authenticate` (1 edge(s))
- `RosterService` (1 edge(s))

### Incoming

- `C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\backend\src\main\java\com\vis\controller\AuthController.java` (1 edge(s))
- `C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\backend\src\main\java\com\vis\controller\RosterController.java` (1 edge(s))
- `C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\backend\src\main\java\com\vis\controller\ScheduleController.java` (1 edge(s))
- `C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\backend\src\main\java\com\vis\controller\SessionController.java` (1 edge(s))
- `C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\backend\src\main\java\com\vis\controller\ShiftController.java` (1 edge(s))
- `C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\backend\src\main\java\com\vis\controller\ShiftRequestController.java` (1 edge(s))
- `C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\backend\src\main\java\com\vis\controller\StaffController.java` (1 edge(s))
