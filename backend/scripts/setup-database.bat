@echo off
REM Database configuration
set DB_HOST=localhost
set DB_PORT=5432
set DB_NAME=tq
set DB_USER=postgres
set DB_PASSWORD=Passwd233.

echo Setting up database schema...

REM Execute schema creation
set PGPASSWORD=%DB_PASSWORD%
psql -h %DB_HOST% -p %DB_PORT% -U %DB_USER% -d %DB_NAME% -f ..\src\main\resources\db\schema.sql

if %ERRORLEVEL% EQU 0 (
    echo Schema created successfully!

    echo Inserting initial data...
    psql -h %DB_HOST% -p %DB_PORT% -U %DB_USER% -d %DB_NAME% -f ..\src\main\resources\db\init-data.sql

    if %ERRORLEVEL% EQU 0 (
        echo Initial data inserted successfully!
    ) else (
        echo Failed to insert initial data
        exit /b 1
    )
) else (
    echo Failed to create schema
    exit /b 1
)

echo Database setup completed!
