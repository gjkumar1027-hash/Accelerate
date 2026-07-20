@echo off
setlocal

set "ROOT=%~dp0"

if not exist "%ROOT%wrapper-service\target\bca-wrapper-service-1.0.0.jar" (
    echo Building wrapper service jar - this only happens once...
    call "%ROOT%tools\apache-maven-3.9.9\bin\mvn.cmd" -q -f "%ROOT%wrapper-service\pom.xml" clean package
)

echo Starting Scorecard Service on port 8001...
start "Scorecard Service" /D "%ROOT%services\scorecard-service" cmd /k "python -m uvicorn main:app --port 8001"

echo Starting Facility Service on port 8002...
start "Facility Service" /D "%ROOT%services\facility-service" cmd /k "python -m uvicorn main:app --port 8002"

echo Starting Cobower Service on port 8003...
start "Cobower Service" /D "%ROOT%services\cobower-service" cmd /k "python -m uvicorn main:app --port 8003"

echo Starting Collateral Service on port 8004...
start "Collateral Service" /D "%ROOT%services\collateral-service" cmd /k "python -m uvicorn main:app --port 8004"

echo Starting Collateral Owner Service on port 8005...
start "Collateral Owner Service" /D "%ROOT%services\collateral-owner-service" cmd /k "python -m uvicorn main:app --port 8005"

echo Starting Balance Sheet Service (Flask) on port 8006...
start "Balance Sheet Service" /D "%ROOT%services\balance-sheet-service" cmd /k "python app.py"

echo Starting BCA Wrapper Service (Java) on port 9090...
start "BCA Wrapper Service" /D "%ROOT%wrapper-service" cmd /k "java -jar target\bca-wrapper-service-1.0.0.jar"

echo Starting BCA React UI on port 5183...
start "BCA UI" /D "%ROOT%bca-ui" cmd /k "npm run dev -- --port 5183"

echo.
echo All services are launching in separate windows:
echo   Scorecard Service         http://localhost:8001
echo   Facility Service          http://localhost:8002
echo   Cobower Service           http://localhost:8003
echo   Collateral Service        http://localhost:8004
echo   Collateral Owner Service  http://localhost:8005
echo   Balance Sheet Service     http://localhost:8006
echo   BCA Wrapper Service       http://localhost:9090
echo   BCA React UI              http://localhost:5183
echo.
echo Close each window to stop that service.
pause
