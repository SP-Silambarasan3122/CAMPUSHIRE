@echo off
title CampusHire Backend
cd /d "%~dp0backend"

where mvn >nul 2>nul
if errorlevel 1 (
  echo Maven is not installed or not added to PATH.
  echo Install Maven, restart Command Prompt, and run this file again.
  pause
  exit /b 1
)

echo Starting CampusHire backend on http://localhost:8080
mvn spring-boot:run
pause
