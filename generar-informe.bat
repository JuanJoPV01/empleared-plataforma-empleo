@echo off
setlocal
cd /d "%~dp0"
chcp 65001 >nul

call exportar.bat
if errorlevel 1 exit /b 1

powershell -NoProfile -ExecutionPolicy Bypass -Command ^
  "$html = (Resolve-Path 'docs\informe.html').Path;" ^
  "$pdf = Join-Path (Get-Location) 'docs\Informe-EmpleaRed.pdf';" ^
  "$edge = 'C:\Program Files (x86)\Microsoft\Edge\Application\msedge.exe';" ^
  "if (-not (Test-Path $edge)) { $edge = 'C:\Program Files\Microsoft\Edge\Application\msedge.exe' };" ^
  "if (-not (Test-Path $edge)) { $edge = 'C:\Program Files\Google\Chrome\Application\chrome.exe' };" ^
  "if (-not (Test-Path $edge)) { Write-Error 'No se encontro Edge ni Chrome para generar el PDF.'; exit 1 };" ^
  "if (Test-Path $pdf) { Remove-Item $pdf -Force };" ^
  "& $edge --headless=new --disable-gpu --no-pdf-header-footer --print-to-pdf=$pdf ([uri]$html).AbsoluteUri;" ^
  "$limite = (Get-Date).AddSeconds(60);" ^
  "while ((-not (Test-Path $pdf)) -and ((Get-Date) -lt $limite)) { Start-Sleep -Milliseconds 500 };" ^
  "if ((Test-Path $pdf) -and ((Get-Item $pdf).Length -gt 0)) { Write-Host '[OK] PDF generado:' $pdf } else { Write-Error 'No se genero el PDF.'; exit 1 }"
exit /b %ERRORLEVEL%
