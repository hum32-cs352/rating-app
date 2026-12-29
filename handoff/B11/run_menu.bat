@echo off
setlocal EnableExtensions
pushd "%~dp0..\.." || exit /b 1
set "SRC=src\pilot\b11\menu"
set "BUILD=out\B11\classes"
if /I "%~1"=="input" goto :prepare
if /I "%~1"=="demo" goto :prepare
if /I "%~1"=="test" goto :prepare
echo Usage: handoff\B11\run_menu.bat input ^| demo ^| test
goto :fail
:prepare
java -version || goto :fail
javac -version || goto :fail
if not exist "%BUILD%" mkdir "%BUILD%"
if not exist "%BUILD%" goto :fail
javac --release 17 -encoding UTF-8 -sourcepath src -d "%BUILD%" "%SRC%\MenuOption.java" "%SRC%\MenuInput.java" "%SRC%\MenuInputTest.java" || goto :fail
if /I "%~1"=="demo" goto :full
java -cp "%BUILD%" pilot.b11.menu.MenuInputTest || goto :fail
if /I "%~1"=="input" goto :ok
:full
if not exist "src\pilot\b08\report\AssessmentViewer.java" goto :needViewer
javac --release 17 -encoding UTF-8 -sourcepath src -d "%BUILD%" "%SRC%\Main.java" "%SRC%\AssessmentMenuController.java" "%SRC%\AssessmentMenuTest.java" || goto :fail
if /I "%~1"=="test" goto :test
java -cp "%BUILD%" pilot.b11.menu.Main || goto :fail
goto :ok
:test
git diff --quiet HEAD -- src handoff/B11/run_menu.bat || goto :needClone
set "B11_COMMIT="
for /f "delims=" %%G in ('git rev-parse --verify HEAD') do set "B11_COMMIT=%%G"
if not defined B11_COMMIT goto :needClone
echo Tested commit: %B11_COMMIT%
java -cp "%BUILD%" pilot.b11.menu.AssessmentMenuTest "%B11_COMMIT%" || goto :fail
if not exist "handoff\B11\test-results.txt" goto :needReport
findstr /L /C:"%B11_COMMIT%" "handoff\B11\test-results.txt" >nul || goto :needReport
type "handoff\B11\test-results.txt"
goto :ok
:needClone
echo Test from a fresh Git clone of the published team/B11 commit, not a ZIP or edited copy.
goto :fail
:needViewer
echo The reviewed viewer is missing. First merge integration after the viewer for issue #16 is merged.
goto :fail
:needReport
echo The report is missing or does not identify this commit. Check AssessmentMenuTest.
:fail
echo B11 stopped. Report the error above on the pull request.
popd
exit /b 1
:ok
popd
exit /b 0
