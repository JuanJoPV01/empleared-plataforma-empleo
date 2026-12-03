@echo off
setlocal EnableDelayedExpansion
cd /d "%~dp0"
chcp 65001 >nul

if defined JAVA_HOME (
    set "JAVAC=%JAVA_HOME%\bin\javac.exe"
) else (
    set "JAVAC=javac"
)

if /I "%JAVAC%"=="javac" (
    where javac >nul 2>nul
    if errorlevel 1 goto sinjdk
) else (
    if not exist "%JAVAC%" goto sinjdk
)

if exist out rmdir /s /q out
mkdir out

set "FUENTES="
for /f "delims=" %%f in ('dir /s /b src\main\java\*.java') do set "FUENTES=!FUENTES! "%%f""

"%JAVAC%" --release 17 -encoding UTF-8 -d out !FUENTES!
if errorlevel 1 (
    echo [ERROR] La compilacion fallo. Revise los mensajes anteriores.
    exit /b 1
)

echo [OK] Compilacion terminada. Clases en out\
exit /b 0

:sinjdk
echo [ERROR] No se encontro javac.
echo Instale JDK 17 o superior, configure JAVA_HOME o agregue javac al PATH.
exit /b 1
