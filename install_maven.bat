@echo off
chcp 65001 >nul
echo ============================================
echo Maven 자동 설치 스크립트
echo ============================================
echo.

REM Maven 버전 설정
set MAVEN_VERSION=3.9.6
set MAVEN_DOWNLOAD_URL=https://archive.apache.org/dist/maven/maven-3/%MAVEN_VERSION%/binaries/apache-maven-%MAVEN_VERSION%-bin.zip
set INSTALL_DIR=C:\apache-maven
set MAVEN_ZIP=%TEMP%\apache-maven.zip

echo [1/5] Maven 다운로드 중...
echo URL: %MAVEN_DOWNLOAD_URL%
echo.

REM PowerShell을 사용하여 Maven 다운로드
powershell -Command "& {$ProgressPreference = 'SilentlyContinue'; Invoke-WebRequest -Uri '%MAVEN_DOWNLOAD_URL%' -OutFile '%MAVEN_ZIP%'}"

if not exist "%MAVEN_ZIP%" (
    echo ✗ Maven 다운로드 실패
    pause
    exit /b 1
)
echo ✓ Maven 다운로드 완료
echo.

echo [2/5] 기존 Maven 제거 중...
if exist "%INSTALL_DIR%" (
    rmdir /s /q "%INSTALL_DIR%"
    echo ✓ 기존 Maven 제거 완료
) else (
    echo ℹ 기존 Maven 없음
)
echo.

echo [3/5] Maven 압축 해제 중...
powershell -Command "& {$ProgressPreference = 'SilentlyContinue'; Expand-Archive -Path '%MAVEN_ZIP%' -DestinationPath 'C:\' -Force}"

REM 압축 해제된 폴더 이름을 apache-maven으로 변경
if exist "C:\apache-maven-%MAVEN_VERSION%" (
    move "C:\apache-maven-%MAVEN_VERSION%" "%INSTALL_DIR%"
)

if not exist "%INSTALL_DIR%" (
    echo ✗ Maven 압축 해제 실패
    pause
    exit /b 1
)
echo ✓ Maven 압축 해제 완료
echo.

echo [4/5] 환경 변수 설정 중...
REM 사용자 환경 변수에 MAVEN_HOME 설정
setx MAVEN_HOME "%INSTALL_DIR%"

REM 사용자 PATH에 Maven bin 추가
for /f "tokens=2*" %%a in ('reg query "HKCU\Environment" /v PATH 2^>nul') do set USER_PATH=%%b
echo %USER_PATH% | findstr /C:"%INSTALL_DIR%\bin" >nul
if %ERRORLEVEL% NEQ 0 (
    setx PATH "%USER_PATH%;%INSTALL_DIR%\bin"
    echo ✓ PATH에 Maven 추가 완료
) else (
    echo ℹ PATH에 이미 Maven이 설정되어 있음
)
echo.

echo [5/5] 임시 파일 정리 중...
del "%MAVEN_ZIP%"
echo ✓ 정리 완료
echo.

echo ============================================
echo ✅ Maven 설치 완료!
echo ============================================
echo.
echo 📍 설치 위치: %INSTALL_DIR%
echo 📍 Maven 버전: %MAVEN_VERSION%
echo.
echo ⚠️  중요: 환경 변수를 적용하려면
echo    1. 이 창을 닫고
echo    2. 새 명령 프롬프트를 열어서
echo    3. 'mvn --version' 명령으로 확인하세요.
echo.
echo 또는 지금 바로 확인하려면:
echo    refreshenv
echo    mvn --version
echo.
echo 그 후 start.bat를 실행하세요.
echo ============================================
echo.

REM 현재 세션에서 즉시 사용할 수 있도록 PATH 설정
set PATH=%INSTALL_DIR%\bin;%PATH%
set MAVEN_HOME=%INSTALL_DIR%

echo 현재 창에서 Maven 버전 확인:
"%INSTALL_DIR%\bin\mvn.cmd" --version
echo.

pause
