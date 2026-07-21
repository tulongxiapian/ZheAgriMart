@echo off
setlocal

call "%~dp0set-runtime-env.bat"
set BASE_DIR=%~dp0..

echo.
echo [INFO] Packaging backend, then opening each business service window.
echo.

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

for %%S in (
  zheagri-product-service
  zheagri-order-service
  zheagri-stock-service
  zheagri-trace-service
  zheagri-supplier-service
  zheagri-marketing-service
  zheagri-logistics-service
  zheagri-settlement-service
  zheagri-statistics-service
  zheagri-admin-bff
  zheagri-mobile-admin-bff
  zheagri-shop-bff
) do (
  start "%%S" "%~dp0run-business-service.bat" %%S
  timeout /t 2 /nobreak >nul
)

echo.
echo [INFO] Business service start commands have been sent.
echo.
pause