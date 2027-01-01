@echo off
setlocal EnableExtensions
pushd "%~dp0..\.." || exit /b 1
set "C09_ID=LOCAL"
set "C09_CLASSES=out\C09\classes"
set "C09_REPORT=out\C09\observed_output.txt"
if not exist "%C09_CLASSES%" mkdir "%C09_CLASSES%"
if not exist "%C09_CLASSES%" goto :fail
java -version || goto :fail
javac -version || goto :fail
java -XshowSettings:properties -version 2>&1 | findstr /C:"java.specification.version = 17" >nul || goto :jdk
javac -version 2>&1 | findstr /B /C:"javac 17" >nul || goto :jdk
if "%~1"=="" goto :build
if /I not "%~1"=="verify" goto :usage
git rev-parse --verify HEAD > "out\C09\commit.txt" || goto :needClone
set /p C09_ID=<"out\C09\commit.txt"
if "%C09_ID%"=="LOCAL" goto :needClone
git status --porcelain --untracked-files=normal > "out\C09\status.txt" || goto :needClone
for %%G in ("out\C09\status.txt") do if %%~zG GTR 0 goto :needClone
:build
echo Tested commit: %C09_ID%
if exist "%C09_REPORT%" del /q "%C09_REPORT%"
if exist "%C09_REPORT%" goto :report
javac --release 17 -encoding UTF-8 -sourcepath src -d "%C09_CLASSES%" @handoff\C09\sources.txt || goto :fail
java -cp "%C09_CLASSES%" test.AssessmentTestRunner %C09_ID% || goto :fail
if not exist "%C09_REPORT%" goto :report
findstr /L /C:"testedCommit: %C09_ID%" "%C09_REPORT%" >nul || goto :report
findstr /L /C:"PASS 12 | FAIL 0 | TOTAL 12" "%C09_REPORT%" >nul || goto :report
echo See %C09_REPORT%
popd
exit /b 0
:usage
echo Use run_demo.bat for practice or run_demo.bat verify for a clean Git clone.
goto :fail
:jdk
echo Use JDK 17 for both java and javac.
goto :fail
:needClone
echo Use a clean Git clone for verify. Check git status and the commit ID.
goto :fail
:report
echo Check the generated report, testedCommit and totals. Do not edit the report.
:fail
echo C09 incomplete. Read the output above. Unfinished TODO methods fail by design.
popd
exit /b 1
