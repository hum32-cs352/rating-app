@echo off
setlocal
rem Downloads Apache POI 5.2.5 and the jars it needs into handoff\B03\lib\.
rem Run from anywhere. Needs an internet connection the first time only.
cd /d "%~dp0"
if not exist lib mkdir lib

set MAVEN=https://repo1.maven.org/maven2

call :get org/apache/poi/poi/5.2.5 poi-5.2.5.jar || goto :fail
call :get org/apache/poi/poi-ooxml/5.2.5 poi-ooxml-5.2.5.jar || goto :fail
call :get org/apache/poi/poi-ooxml-lite/5.2.5 poi-ooxml-lite-5.2.5.jar || goto :fail
call :get org/apache/xmlbeans/xmlbeans/5.2.0 xmlbeans-5.2.0.jar || goto :fail
call :get org/apache/commons/commons-compress/1.25.0 commons-compress-1.25.0.jar || goto :fail
call :get commons-io/commons-io/2.15.0 commons-io-2.15.0.jar || goto :fail
call :get commons-codec/commons-codec/1.16.0 commons-codec-1.16.0.jar || goto :fail
call :get org/apache/commons/commons-lang3/3.14.0 commons-lang3-3.14.0.jar || goto :fail
call :get org/apache/commons/commons-collections4/4.4 commons-collections4-4.4.jar || goto :fail
call :get org/apache/commons/commons-math3/3.6.1 commons-math3-3.6.1.jar || goto :fail
call :get com/zaxxer/SparseBitSet/1.3 SparseBitSet-1.3.jar || goto :fail
call :get org/apache/logging/log4j/log4j-api/2.21.1 log4j-api-2.21.1.jar || goto :fail
call :get com/github/virtuald/curvesapi/1.08 curvesapi-1.08.jar || goto :fail

echo.
echo Apache POI 5.2.5 is ready in handoff\B03\lib\
exit /b 0

:get
rem %1 = folder on Maven Central, %2 = jar file name
if exist "lib\%2" exit /b 0
echo Downloading %2
powershell -NoProfile -ExecutionPolicy Bypass -Command "[Net.ServicePointManager]::SecurityProtocol=[Net.SecurityProtocolType]::Tls12; Invoke-WebRequest -UseBasicParsing -Uri '%MAVEN%/%1/%2' -OutFile 'lib\%2'"
if errorlevel 1 (
  if exist "lib\%2" del "lib\%2"
  exit /b 1
)
exit /b 0

:fail
echo.
echo POI SETUP FAILED. Check the internet connection and run setup_poi.bat again.
exit /b 1
