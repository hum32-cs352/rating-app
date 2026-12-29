@echo off
setlocal
rem Run from anywhere: this script moves to the project root.
cd /d "%%~dp0..\.."

if not exist handoff\B03\lib\poi-5.2.5.jar (
  call handoff\B03\setup_poi.bat
  if errorlevel 1 goto :fail
)

rem Only the B03 build folder is removed. Nothing else is deleted.
if exist out\b03 rmdir /s /q out\b03
mkdir out\b03

echo === Compiling ===
javac --release 17 -encoding UTF-8 -cp "handoff\B03\lib\*" -sourcepath src -d out\b03 @handoff\B03\sources.txt
if errorlevel 1 goto :fail

if /I "%%~1"=="office" (
  if "%%~2"=="" (
    echo BLOCKED
    goto :fail
  )
  java -cp "out\b03;handoff\B03\lib\*" collection.OfficeCounts "%%~2"
  if errorlevel 1 goto :fail
  exit /b 0
)

echo.
echo === RegisterDemo ===
java -cp "out\b03;handoff\B03\lib\*" collection.RegisterDemo
if errorlevel 1 goto :fail

echo.
echo === AttendanceReaderDemo ===
java -cp "out\b03;handoff\B03\lib\*" collection.AttendanceReaderDemo
if errorlevel 1 goto :fail

echo.
echo === RosterReloadDemo ===
java -cp "out\b03;handoff\B03\lib\*" collection.RosterReloadDemo
if errorlevel 1 goto :fail

echo.
echo ALL B03 DEMOS PASSED
exit /b 0

:fail
echo.
echo B03 DEMO FAILED
exit /b 1
