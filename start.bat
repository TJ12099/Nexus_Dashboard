@echo off
rem Starts the Nexus Client Hub: the Java API (port 8080) and the React web app (port 5173).
rem Both run inside this window. Close the window to stop them.
title Nexus Client Hub
setlocal
cd /d "%~dp0"

where mvn >nul 2>nul
if %errorlevel%==0 (
  rem Maven is installed on this computer.
) else if exist "%~dp0tools\apache-maven-3.9.11\bin\mvn.cmd" (
  set "JAVA_HOME=%~dp0tools\jdk-17.0.20.1+1"
  set "PATH=%~dp0tools\apache-maven-3.9.11\bin;%PATH%"
) else (
  echo Maven was not found. Install Java 17 and Maven 3.9+ first.
  pause
  exit /b 1
)

where npm >nul 2>nul
if not %errorlevel%==0 (
  echo Node.js was not found. Install Node.js 20 or newer first.
  pause
  exit /b 1
)

if not exist "frontend\node_modules" (
  echo Installing web app packages...
  pushd frontend
  call npm install
  popd
)

curl -s -o nul http://localhost:8080/api/auth/me
if %errorlevel%==0 (
  echo The API is already running.
) else (
  echo Starting the API. This takes about 30 seconds...
  start "" /b /d "%~dp0backend" cmd /c "mvn -q spring-boot:run"
)

curl -s -o nul http://localhost:5173
if %errorlevel%==0 (
  echo The web app is already running.
) else (
  echo Starting the web app...
  start "" /b /d "%~dp0frontend" cmd /c "npm run dev"
)

set /a tries=0
:wait
set /a tries+=1
if %tries% gtr 90 (
  echo.
  echo Nexus did not start within 3 minutes. Check the messages above for errors.
  pause
  exit /b 1
)
ping -n 3 127.0.0.1 >nul
curl -s -o nul http://localhost:8080/api/auth/me
if not %errorlevel%==0 goto wait
curl -s -o nul http://localhost:5173
if not %errorlevel%==0 goto wait

start "" http://localhost:5173
echo.
echo ============================================================
echo  Nexus is running at http://localhost:5173
echo  Keep this window open while you use the app.
echo  Close this window to stop Nexus.
echo ============================================================
echo.
