@echo off
setlocal
cd /d "%~dp0"
docker compose --env-file "%LOCALAPPDATA%\NoticeNest\mysql.env" stop db
