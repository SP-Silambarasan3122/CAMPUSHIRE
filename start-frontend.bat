@echo off
title CampusHire Frontend
cd /d "%~dp0frontend"

where npm >nul 2>nul
if errorlevel 1 (
  echo Node.js and npm are not installed or not added to PATH.
  pause
  exit /b 1
)

if not exist node_modules (
  echo Installing frontend packages...
  call npm install
  if errorlevel 1 (
    echo Package installation failed.
    pause
    exit /b 1
  )
)

echo Starting CampusHire frontend on http://localhost:5173
call npm run dev
pause
