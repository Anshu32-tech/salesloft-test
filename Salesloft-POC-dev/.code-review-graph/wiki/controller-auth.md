# controller-auth

## Overview

Directory-based community: backend/src/main/java/com/vis/controller

- **Size**: 3 nodes
- **Cohesion**: 0.1667
- **Dominant Language**: java

## Members

| Name | Kind | File | Lines |
|------|------|------|-------|
| AuthController | Class | C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Vista_POC\backend\src\main\java\com\vis\controller\AuthController.java | 14-39 |
| login@PostMapping[0:0] POST /api/v1/auth/login | Endpoint | C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Vista_POC\backend\src\main\java\com\vis\controller\AuthController.java | 22-22 |
| login | Function | C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Vista_POC\backend\src\main\java\com\vis\controller\AuthController.java | 22-38 |

## Execution Flows

- **login** (criticality: 0.81, depth: 3)

## Dependencies

### Outgoing

- `info` (2 edge(s))
- `C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Vista_POC\backend\src\main\java\com\vis\dto\LoginRequest.java::LoginRequest.getUsername` (2 edge(s))
- `AuthenticationService` (1 edge(s))
- `toString` (1 edge(s))
- `randomUUID` (1 edge(s))
- `C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Vista_POC\backend\src\main\java\com\vis\service\AuthenticationService.java::AuthenticationService.authenticate` (1 edge(s))
- `ok` (1 edge(s))

### Incoming

- `C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Vista_POC\backend\src\main\java\com\vis\controller\AuthController.java` (1 edge(s))
