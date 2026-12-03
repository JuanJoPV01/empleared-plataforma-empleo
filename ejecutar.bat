@echo off
setlocal
cd /d "%~dp0"
chcp 65001 >nul

if not exist out\com\empleared\Main.class (
    call compilar.bat
    if errorlevel 1 exit /b 1
)

if defined JAVA_HOME (
    set "JAVA=%JAVA_HOME%\bin\java.exe"
) else (
    set "JAVA=java"
)

"%JAVA%" -Dfile.encoding=UTF-8 -Dstdout.encoding=UTF-8 -Dstderr.encoding=UTF-8 -cp out com.empleared.Main %*
exit /b %ERRORLEVEL%
