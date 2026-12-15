@echo off
setlocal
cd /d "%~dp0"
docker info >nul 2>&1
if errorlevel 1 (
    echo Start Docker Desktop in Linux containers mode and try again.
    exit /b 1
)
docker compose version || exit /b 1
set "CONFIG=%LOCALAPPDATA%\NoticeNest"
if not exist "%CONFIG%" mkdir "%CONFIG%"
if not exist "%CONFIG%\mysql.env" (
    powershell.exe -NoProfile -Command "$ErrorActionPreference='Stop'; $file=Join-Path $env:CONFIG 'mysql.env'; Set-Content -LiteralPath $file -Encoding ASCII -Value ('NOTICE_PASSWORD='+[guid]::NewGuid().ToString('N'))"
    if errorlevel 1 exit /b 1
)
set "NOTICE_PASSWORD="
docker compose --env-file "%CONFIG%\mysql.env" build app || exit /b 1
docker compose --env-file "%CONFIG%\mysql.env" up -d --wait db || exit /b 1
docker compose --env-file "%CONFIG%\mysql.env" run --rm --no-deps app MySqlTest || exit /b 1
docker compose --env-file "%CONFIG%\mysql.env" run --rm --no-deps app main
exit /b %errorlevel%
