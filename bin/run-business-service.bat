@echo off
setlocal

call "%~dp0set-runtime-env.bat"
if "%~1"=="" (
  echo.
  echo [ERROR] Missing service name. Example: run-business-service.bat zheagri-product-service
  echo.
  pause
  exit /b 1
)

set SERVICE_NAME=%~1
set BASE_DIR=%~dp0..
set JAR_PATH=%BASE_DIR%\zheagri-business\%SERVICE_NAME%\target\%SERVICE_NAME%.jar

echo.
echo [INFO] Starting %SERVICE_NAME%.
echo.

if not exist "%JAR_PATH%" (
  echo [INFO] Jar not found: %JAR_PATH%
  echo [INFO] Packaging backend from project root...
  pushd "%BASE_DIR%"
  call mvn -DskipTests package
  if errorlevel 1 (
    echo.
    echo [ERROR] Maven package failed. Check the output above.
    popd
    pause
    exit /b 1
  )
  popd
)

if not exist "%JAR_PATH%" (
  echo.
  echo [ERROR] Service jar still not found: %JAR_PATH%
  pause
  exit /b 1
)

set JAVA_OPTS=-Xms256m -Xmx768m -XX:MetaspaceSize=128m -XX:MaxMetaspaceSize=512m

pushd "%BASE_DIR%"
java -Dfile.encoding=utf-8 %JAVA_OPTS% -jar "%JAR_PATH%"
popd

pause