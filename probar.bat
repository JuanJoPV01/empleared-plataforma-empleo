@echo off
setlocal EnableDelayedExpansion
cd /d "%~dp0"
chcp 65001 >nul

call compilar.bat
if errorlevel 1 exit /b 1

if defined JAVA_HOME (
    set "JAVAC=%JAVA_HOME%\bin\javac.exe"
    set "JAVA=%JAVA_HOME%\bin\java.exe"
) else (
    set "JAVAC=javac"
    set "JAVA=java"
)

if exist out-test rmdir /s /q out-test
mkdir out-test

set "FUENTES="
for /f "delims=" %%f in ('dir /s /b src\test\java\*.java') do set "FUENTES=!FUENTES! "%%f""

"%JAVAC%" --release 17 -encoding UTF-8 -cp out -d out-test !FUENTES!
if errorlevel 1 (
    echo [ERROR] No se pudieron compilar las pruebas.
    exit /b 1
)

"%JAVA%" -Dfile.encoding=UTF-8 -Dstdout.encoding=UTF-8 -Dstderr.encoding=UTF-8 -cp "out;out-test" com.empleared.pruebas.PruebasSistema
exit /b %ERRORLEVEL%
