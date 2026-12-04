@echo off
chcp 65001 >nul
setlocal enabledelayedexpansion
title ADB Ruina - Force Dynamic Island Overlay

set "PKG=com.ruina.ruinamusic"

echo ============================================
echo   ADB Ruina - Paksa izin Dynamic Island
echo ============================================
echo.

REM ---- 1. Cari adb.exe ----
set "ADB="
if exist "%LOCALAPPDATA%\Android\Sdk\platform-tools\adb.exe" set "ADB=%LOCALAPPDATA%\Android\Sdk\platform-tools\adb.exe"
if not defined ADB if exist "%ANDROID_HOME%\platform-tools\adb.exe" set "ADB=%ANDROID_HOME%\platform-tools\adb.exe"
if not defined ADB if exist "%USERPROFILE%\AppData\Local\Android\Sdk\platform-tools\adb.exe" set "ADB=%USERPROFILE%\AppData\Local\Android\Sdk\platform-tools\adb.exe"
if not defined ADB for /f "delims=" %%i in ('where adb 2^>nul') do set "ADB=%%i"
if not defined ADB (
    echo [ERROR] adb.exe tidak ditemukan.
    echo Cek Android SDK / platform-tools.
    goto :end
)
echo [OK] adb: %ADB%
echo.

REM ---- 2. Deteksi perangkat (dengan timeout di server) ----
echo Menunggu perangkat...
"%ADB%" kill-server >nul 2>&1

REM jalankan start-server di background dengan timeout 10s
start "ADB_SRV" /b cmd /c ""%ADB%" start-server" >nul 2>&1
set "SRV_WAIT=0"
:waitsrv
ping -n 2 127.0.0.1 >nul
set /a SRV_WAIT+=1
"%ADB%" devices 2>nul | findstr /i "device" >nul && goto :srvok
if %SRV_WAIT% geq 10 goto :srvok
goto :waitsrv
:srvok

set "FOUND="
for /f "delims=" %%d in ('"%ADB%" devices 2^>nul') do call :chk "%%d"
if not defined FOUND (
    echo [ERROR] Tidak ada perangkat terhubung.
    echo Pastikan: USB debugging aktif, kabel data, prompt izin di-Allow.
    goto :end
)
echo.

REM ---- 3. Pastikan paket terinstal ----
"%ADB%" shell pm list packages 2>nul | findstr /c:"%PKG%" >nul
if errorlevel 1 (
    echo [WARN] Paket %PKG% tidak ditemukan di perangkat.
    echo Cek nama paket atau sideload APK dulu.
) else (
    echo [OK] Paket %PKG% terinstal.
)
echo.

REM ---- 4. Paksa izin overlay ----
echo Memberi izin SYSTEM_ALERT_WINDOW (Tampilkan di atas aplikasi lain)...
"%ADB%" shell appops set %PKG% SYSTEM_ALERT_WINDOW allow
if errorlevel 1 (
    echo [ERROR] Gagal set izin via appops.
    goto :end
)
echo [OK] appops set SYSTEM_ALERT_WINDOW = allow
echo.

REM ---- 5. Verifikasi ----
echo Verifikasi izin...
for /f "delims=" %%r in ('"%ADB%" shell appops get %PKG% SYSTEM_ALERT_WINDOW 2^>nul') do echo   - %%r

echo.
echo ============================================
echo   Selesai. Coba aktifkan Dynamic Island di HP.
echo ============================================

:end
pause
exit /b 0

:chk
set "L=%~1"
if "%L%"=="" exit /b 0
if "%L%"=="List of devices attached" exit /b 0
set "FOUND=1"
echo [OK] Perangkat: %L%
exit /b 0
