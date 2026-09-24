@echo off
set PGBIN="C:\Program Files\PostgreSQL\18\bin"

echo Enter the postgres superuser password when prompted.
%PGBIN%\psql.exe -U postgres -h localhost -p 5433 -c "DO $$ BEGIN IF NOT EXISTS (SELECT FROM pg_roles WHERE rolname = 'vis_user') THEN CREATE ROLE vis_user LOGIN PASSWORD 'vis_password'; END IF; END $$;"
%PGBIN%\psql.exe -U postgres -h localhost -p 5433 -tc "SELECT 1 FROM pg_database WHERE datname = 'vis_db'" | findstr /C:"1" >nul
if errorlevel 1 (
    %PGBIN%\createdb.exe -U postgres -h localhost -p 5433 -O vis_user vis_db
) else (
    echo vis_db already exists, skipping create.
)
%PGBIN%\psql.exe -U postgres -h localhost -p 5433 -c "GRANT ALL PRIVILEGES ON DATABASE vis_db TO vis_user;"

echo Done. vis_user / vis_password / vis_db are ready on localhost:5433.
