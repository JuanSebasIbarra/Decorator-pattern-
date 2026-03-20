@echo off
REM Script de utilidad para compilar y ejecutar el sistema de torres defensivas
REM Uso: run.bat [compile|run|web|clean|help]

setlocal enabledelayedexpansion

set "PROJECT_DIR=%~dp0"
set "SRC_DIR=%PROJECT_DIR%src"
set "BIN_DIR=%PROJECT_DIR%bin"

REM Funciones
:main
if "%1%"=="" (
    call :show_help
    exit /b 0
)

if /i "%1%"=="compile" (
    call :compile
) else if /i "%1%"=="run" (
    call :run_main
) else if /i "%1%"=="web" (
    call :run_web
) else if /i "%1%"=="clean" (
    call :clean
) else if /i "%1%"=="help" (
    call :show_help
) else (
    echo Comando desconocido: %1%
    call :show_help
)
exit /b %errorlevel%

:compile
cls
echo.
echo [96m╔════════════════════════════════════════╗[0m
echo [96m║  ^!^! SISTEMA DE TORRES DEFENSIVAS      ║[0m
echo [96m╚════════════════════════════════════════╝[0m
echo.
echo [96mCompilando proyecto...[0m
echo.

if not exist "%BIN_DIR%" (
    mkdir "%BIN_DIR%"
    echo [93m^!^! Directorio bin creado[0m
)

javac -d "%BIN_DIR%" ^
    "%SRC_DIR%\model\*.java" ^
    "%SRC_DIR%\model\decorators\*.java" ^
    "%SRC_DIR%\controller\*.java" ^
    "%SRC_DIR%\server\*.java" ^
    "%SRC_DIR%\Main.java"

if %errorlevel% neq 0 (
    echo [91m^! Error en la compilación[0m
    exit /b 1
)

echo [92m^! Compilación exitosa[0m
exit /b 0

:run_main
cls
echo.
echo [96m╔════════════════════════════════════════╗[0m
echo [96m║  ^!^! SISTEMA DE TORRES DEFENSIVAS      ║[0m
echo [96m╚════════════════════════════════════════╝[0m
echo.

if not exist "%BIN_DIR%" (
    call :compile
)

echo [96mEjecutando ejemplos en consola...[0m
echo.
cd /d "%BIN_DIR%"
java Main
cd /d "%PROJECT_DIR%"
exit /b 0

:run_web
cls
echo.
echo [96m╔════════════════════════════════════════╗[0m
echo [96m║  ^!^! SISTEMA DE TORRES DEFENSIVAS      ║[0m
echo [96m╚════════════════════════════════════════╝[0m
echo.

if not exist "%BIN_DIR%" (
    call :compile
)

echo [96mIniciando servidor web...[0m
echo [93m^!^! Asegúrate de que Main.java tenga descomentada:[0m
echo [93m^!^! WebServer.main(new String^[^]{})^;[0m
echo.
echo [93m^!^! Accede a: http://localhost:8080[0m
echo.

cd /d "%BIN_DIR%"
java Main
cd /d "%PROJECT_DIR%"
exit /b 0

:clean
cls
echo.
echo [96m╔════════════════════════════════════════╗[0m
echo [96m║  ^!^! SISTEMA DE TORRES DEFENSIVAS      ║[0m
echo [96m╚════════════════════════════════════════╝[0m
echo.
echo [96mLimpiando archivos compilados...[0m
echo.

if exist "%BIN_DIR%" (
    rmdir /s /q "%BIN_DIR%"
    echo [92m^! Directorio bin eliminado[0m
) else (
    echo [93m^!^! No hay archivos compilados que limpiar[0m
)
exit /b 0

:show_help
cls
echo.
echo [96m╔════════════════════════════════════════╗[0m
echo [96m║  ^!^! Sistema de Torres Defensivas      ║[0m
echo [96m╚════════════════════════════════════════╝[0m
echo.
echo [92mUso:[0m run.bat [comando]
echo.
echo [92mComandos disponibles:[0m
echo.
echo  [93mcompile[0m     Compilar el proyecto
echo  [93mrun[0m         Ejecutar ejemplos en consola
echo  [93mweb[0m         Iniciar servidor web ^(puerto 8080^)
echo  [93mclean[0m       Limpiar archivos compilados
echo  [93mhelp[0m        Mostrar esta ayuda
echo.
echo [92mEjemplos:[0m
echo.
echo  run.bat compile           ^! Compilar
echo  run.bat run               ^! Ejecutar consola
echo  run.bat web               ^! Servidor web
echo  run.bat clean             ^! Limpiar
echo.
echo [92mFlujo típico:[0m
echo.
echo  1. run.bat compile
echo  2. run.bat run                ^! Para ejemplos en consola
echo     O
echo     run.bat web                ^! Para interfaz web
echo.
exit /b 0

endlocal

