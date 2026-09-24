# config-cors

## Overview

Directory-based community: backend/src/main/java/com/vis/config

- **Size**: 5 nodes
- **Cohesion**: 0.0833
- **Dominant Language**: java

## Members

| Name | Kind | File | Lines |
|------|------|------|-------|
| CorsConfig | Class | E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\config\CorsConfig.java | 13-35 |
| corsConfigurationSource | Function | E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\config\CorsConfig.java | 19-34 |
| SecurityConfig | Class | E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\config\SecurityConfig.java | 15-55 |
| passwordEncoder | Function | E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\config\SecurityConfig.java | 22-25 |
| securityFilterChain | Function | E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\config\SecurityConfig.java | 27-54 |

## Execution Flows

No execution flows pass through this community.

## Dependencies

### Outgoing

- `asList` (3 edge(s))
- `config:cors.allowedOrigins` (1 edge(s))
- `CorsConfiguration` (1 edge(s))
- `setAllowedOrigins` (1 edge(s))
- `split` (1 edge(s))
- `setAllowedMethods` (1 edge(s))
- `setAllowedHeaders` (1 edge(s))
- `setExposedHeaders` (1 edge(s))
- `of` (1 edge(s))
- `setAllowCredentials` (1 edge(s))
- `setMaxAge` (1 edge(s))
- `UrlBasedCorsConfigurationSource` (1 edge(s))
- `registerCorsConfiguration` (1 edge(s))
- `JwtAuthenticationFilter` (1 edge(s))
- `BCryptPasswordEncoder` (1 edge(s))

### Incoming

- `E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\config\CorsConfig.java` (1 edge(s))
- `E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\config\SecurityConfig.java` (1 edge(s))
