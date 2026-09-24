# controller-controller

## Overview

Directory-based community: backend/src/main/java/com/vis/controller

- **Size**: 25 nodes
- **Cohesion**: 0.1869
- **Dominant Language**: java

## Members

| Name | Kind | File | Lines |
|------|------|------|-------|
| AuthController | Class | E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\controller\AuthController.java | 14-39 |
| login@PostMapping[0:0] POST /api/v1/auth/login | Endpoint | E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\controller\AuthController.java | 22-22 |
| login | Function | E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\controller\AuthController.java | 22-38 |
| ScheduleController | Class | E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\controller\ScheduleController.java | 13-39 |
| getMySchedule@GetMapping[0:0] GET /api/v1/schedule/me | Endpoint | E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\controller\ScheduleController.java | 22-22 |
| getMySchedule | Function | E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\controller\ScheduleController.java | 22-38 |
| SessionController | Class | E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\controller\SessionController.java | 13-53 |
| logout@PostMapping[0:0] POST /api/v1/auth/logout | Endpoint | E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\controller\SessionController.java | 21-21 |
| logout | Function | E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\controller\SessionController.java | 21-35 |
| validateSession@GetMapping[0:0] GET /api/v1/auth/me | Endpoint | E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\controller\SessionController.java | 37-37 |
| validateSession | Function | E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\controller\SessionController.java | 37-52 |
| ShiftRequestController | Class | E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\controller\ShiftRequestController.java | 17-63 |
| getMyShiftRequests@GetMapping[0:0] GET /api/v1/shift-requests/me | Endpoint | E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\controller\ShiftRequestController.java | 26-26 |
| getMyShiftRequests | Function | E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\controller\ShiftRequestController.java | 26-42 |
| createShiftRequest@PostMapping[0:0] POST /api/v1/shift-requests | Endpoint | E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\controller\ShiftRequestController.java | 44-44 |
| createShiftRequest | Function | E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\controller\ShiftRequestController.java | 44-62 |
| StaffController | Class | E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\controller\StaffController.java | 20-102 |
| createStaff@PostMapping[0:0] POST /api/v1/staff | Endpoint | E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\controller\StaffController.java | 29-29 |
| createStaff | Function | E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\controller\StaffController.java | 29-43 |
| listStaff@GetMapping[0:0] GET /api/v1/staff | Endpoint | E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\controller\StaffController.java | 45-45 |
| listStaff | Function | E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\controller\StaffController.java | 45-68 |
| updateStaff@PutMapping[0:0] PUT /api/v1/staff/{id} | Endpoint | E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\controller\StaffController.java | 70-70 |
| updateStaff | Function | E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\controller\StaffController.java | 70-85 |
| deactivateStaff@DeleteMapping[0:0] DELETE /api/v1/staff/{id} | Endpoint | E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\controller\StaffController.java | 87-87 |
| deactivateStaff | Function | E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\controller\StaffController.java | 87-101 |

## Execution Flows

- **getMyShiftRequests** (criticality: 0.88, depth: 2)
- **createShiftRequest** (criticality: 0.85, depth: 2)
- **login** (criticality: 0.81, depth: 3)
- **validateSession** (criticality: 0.80, depth: 2)
- **logout** (criticality: 0.77, depth: 2)
- **listStaff** (criticality: 0.74, depth: 3)
- **getMySchedule** (criticality: 0.74, depth: 2)
- **createStaff** (criticality: 0.73, depth: 3)
- **updateStaff** (criticality: 0.72, depth: 3)
- **deactivateStaff** (criticality: 0.72, depth: 2)

## Dependencies

### Outgoing

- `info` (16 edge(s))
- `toString` (10 edge(s))
- `randomUUID` (10 edge(s))
- `ok` (8 edge(s))
- `E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\security\SecurityContextHelper.java::SecurityContextHelper.extractUserIdFromToken` (7 edge(s))
- `SecurityContextHelper` (3 edge(s))
- `E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\dto\LoginRequest.java::LoginRequest.getUsername` (2 edge(s))
- `body` (2 edge(s))
- `status` (2 edge(s))
- `AuthenticationService` (1 edge(s))
- `E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\service\AuthenticationService.java::AuthenticationService.authenticate` (1 edge(s))
- `ScheduleService` (1 edge(s))
- `E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\service\ScheduleService.java::ScheduleService.getScheduleForUser` (1 edge(s))
- `SessionService` (1 edge(s))
- `E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\service\SessionService.java::SessionService.logout` (1 edge(s))

### Incoming

- `E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\controller\AuthController.java` (1 edge(s))
- `E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\controller\ScheduleController.java` (1 edge(s))
- `E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\controller\SessionController.java` (1 edge(s))
- `E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\controller\ShiftRequestController.java` (1 edge(s))
- `E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\controller\StaffController.java` (1 edge(s))
