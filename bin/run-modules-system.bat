@echo off
setlocal
call "%~dp0set-runtime-env.bat"

set BASE_DIR=%~dp0..
set TARGET_DIR=%BASE_DIR%\ruoyi-modules\ruoyi-system\target

echo.
echo [INFO] Starting System service from jar.
echo.

pushd "%TARGET_DIR%"
set JAVA_OPTS=-Xms512m -Xmx1024m -XX:MetaspaceSize=128m -XX:MaxMetaspaceSize=512m
java -Dfile.encoding=utf-8 %JAVA_OPTS% -jar ruoyi-modules-system.jar
popd

pause