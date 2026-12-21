@echo off
rem Java -> C (TeaVM) -> native Windows executable (MSVC), see targets/plantuml-c/README.md
rem Usage: compilec.bat [x64|ARM64]   (default: the architecture of this machine). Set SKIP_GENERATE=1 to skip the TeaVM step and only redo the C build
rem The work is done by "gradlew :plantuml-c:cBuild", which also finds cmake.exe (PATH, CMAKE_EXE,
rem the standard CMake folders, then the CMake bundled with Visual Studio). This script only copies
rem the executable to the root of the repository.
setlocal

cd /d "%~dp0"

set "PLATFORM=%~1"
if "%PLATFORM%"=="" (
	if /i "%PROCESSOR_ARCHITECTURE%"=="ARM64" (set "PLATFORM=ARM64") else (set "PLATFORM=x64")
)

set "SKIP="
if defined SKIP_GENERATE (
	echo SKIP_GENERATE is set, the C sources are not generated again
	set "SKIP=-x :plantuml-c:cGenerate"
)

echo === Building plantuml.exe (%PLATFORM%) ===
call gradlew.bat :plantuml-c:cBuild -PcPlatform=%PLATFORM% %SKIP%
if errorlevel 1 goto :error

set "EXE="
for /r "targets\plantuml-c\build\generated\teavm\c\bin" %%f in (plantuml.exe) do if exist "%%f" set "EXE=%%f"
if "%EXE%"=="" goto :error

rem Copy the executable to the repository root (the current directory)
copy /y "%EXE%" "%~dp0plantuml.exe" >nul
if errorlevel 1 goto :error

echo.
echo Done: %~dp0plantuml.exe
echo Try:  plantuml.exe --help
exit /b 0

:error
echo.
echo Build failed.
exit /b 1
