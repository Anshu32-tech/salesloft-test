@echo off
setlocal enabledelayedexpansion

for /f "usebackq tokens=1,* delims==" %%A in ("..\.env") do (
    if "%%A"=="POSTGRES_USER" set "PGUSER=%%B"
    if "%%A"=="POSTGRES_PASSWORD" set "PGPASS=%%B"
)

set "DB_URL=jdbc:postgresql://localhost:5433/vis_db"
set "DB_USERNAME=%PGUSER%"
set "DB_PASSWORD=%PGPASS%"

mvn -Dspring-boot.run.jvmArguments="-Duser.timezone=UTC" spring-boot:run
