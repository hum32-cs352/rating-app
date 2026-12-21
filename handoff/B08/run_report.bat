
@echo off
setlocal

pushd "%~dp0..\.." || goto folderError

if exist "out\B08" rmdir /s /q "out\B08"
mkdir "out\B08" || goto buildError

echo.
echo ===== B08 COMPILATION =====
javac --release 17 -encoding UTF-8 -d "out\B08" @handoff\B08\sources.txt || goto buildError

echo.
echo ===== REPORT TABLE TESTS =====
java -cp "out\B08" pilot.b08.report.ReportTableTest || goto buildError

echo.
echo ===== REPORT WRITER TESTS =====
java -cp "out\B08" pilot.b08.report.ReportWriterTest || goto buildError

echo.
echo ===== VIEWER VALIDATION TESTS =====
java -cp "out\B08" pilot.b08.report.AssessmentViewerValidationCheck || goto buildError

echo.
echo ===== INTEGRATED EXPORT DEMO =====
java -cp "out\B08" pilot.b08.report.IntegratedReportDemo || goto buildError

echo.
echo ===== B08 MAIN DEMO =====
if exist "reports\CS352_2026_SemesterII_B_overview.csv" del /q "reports\CS352_2026_SemesterII_B_overview.csv"
if exist "reports\CS352_2026_SemesterII_B_overview.txt" del /q "reports\CS352_2026_SemesterII_B_overview.txt"
java -cp "out\B08" pilot.b08.report.Main || goto buildError

echo.
echo ===== ALL B08 CHECKS PASSED =====

popd
pause
exit /b 0

:buildError
echo.
echo BUILD OR RUN FAILED. Do not submit as PASS.
popd
pause
exit /b 1

:folderError
echo Cannot open the repository folder.
pause
exit /b 1
