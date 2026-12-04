@echo off
setlocal
rem Script lives in handoff\C06, so the repository root is two levels up.
pushd "%~dp0..\.." || goto folderError

if exist "out\C06" rmdir /s /q "out\C06"
mkdir "out\C06" || goto buildError

javac --release 17 -encoding UTF-8 -d "out\C06" @handoff/C06/sources.txt || goto buildError

java -cp "out\C06" domain.midterm.MidtermDemo || goto buildError
java -cp "out\C06" domain.midterm.Main 25 18 || goto buildError
java -cp "out\C06" domain.midterm.Main 30 18 || goto buildError
java -cp "out\C06" domain.midterm.Main 20 18 || goto buildError

popd
pause
exit /b 0

:buildError
echo.
echo BUILD, CHECK OR RUN FAILED. Do not submit as PASS.
popd
pause
exit /b 1

:folderError
echo Cannot open the repository folder.
pause
exit /b 1