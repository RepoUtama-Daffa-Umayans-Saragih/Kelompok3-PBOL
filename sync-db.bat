@echo off
setlocal EnableExtensions
chcp 65001 >nul 2>&1

set "ROOT_DIR=%~dp0"
set "MVNW=%ROOT_DIR%tampilan-awal\mvnw.cmd"
set "POM=%ROOT_DIR%tampilan-awal\pom.xml"

if not exist "%MVNW%" (
    echo [ERROR] Maven Wrapper tidak ditemukan di: "%MVNW%"
    exit /b 1
)

if "%~1"=="" (
    call "%MVNW%" -q -f "%POM%" compile exec:java -Dexec.mainClass="arenaforge.db.DbSyncCli"
) else (
    call "%MVNW%" -q -f "%POM%" compile exec:java -Dexec.mainClass="arenaforge.db.DbSyncCli" -Dexec.args="%*"
)
set "EXIT_CODE=%ERRORLEVEL%"

echo.
if "%EXIT_CODE%"=="0" (
    echo [SELESAI] Operasi sinkronisasi ArenaForge selesai.
) else (
    echo [GAGAL] Proses berakhir dengan kode error %EXIT_CODE%.
)

if "%~1"=="" if not defined CI if not defined ARENAFORGE_NO_PAUSE (
    powershell -NoProfile -Command "Add-Type -Name K -Namespace W -MemberDefinition '[DllImport(\"kernel32.dll\")]public static extern int GetConsoleProcessList(int[] p,int c);'; $p=New-Object int[] 4; if([W.K]::GetConsoleProcessList($p,4) -le 2 -and -not [Console]::IsInputRedirected){exit 0}else{exit 1}" >nul 2>&1
    if not errorlevel 1 pause
)

exit /b %EXIT_CODE%
