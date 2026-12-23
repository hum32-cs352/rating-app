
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
rem Generated report files are written inside out\B08, which is recreated every run.
pushd "out\B08" || goto buildError
java -cp "." pilot.b08.report.IntegratedReportDemo
if errorlevel 1 goto popError

echo.
echo ===== B08 MAIN DEMO (CSV) =====
java -cp "." pilot.b08.report.Main csv
if errorlevel 1 goto popError

echo.
echo ===== B08 MAIN DEMO (TXT) =====
java -cp "." pilot.b08.report.Main txt
if errorlevel 1 goto popError
popd

echo.
echo ===== ALL B08 CHECKS PASSED =====

popd
pause
exit /b 0

:popError
popd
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
