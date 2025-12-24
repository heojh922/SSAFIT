@echo off
chcp 65001 >nul
echo ============================================
echo SSAFIT 프로젝트 원클릭 실행
echo ============================================
echo.

REM Maven 경로 자동 탐지
set MAVEN_CMD=mvn
where mvn >nul 2>&1
if %ERRORLEVEL% NEQ 0 (
    REM 일반적인 Maven 설치 경로들 확인
    if exist "C:\apache-maven\bin\mvn.cmd" (
        set MAVEN_CMD=C:\apache-maven\bin\mvn.cmd
    ) else if exist "C:\Program Files\Apache\Maven\bin\mvn.cmd" (
        set MAVEN_CMD="C:\Program Files\Apache\Maven\bin\mvn.cmd"
    ) else if exist "%MAVEN_HOME%\bin\mvn.cmd" (
        set MAVEN_CMD=%MAVEN_HOME%\bin\mvn.cmd
    ) else (
        echo ✗ Maven을 찾을 수 없습니다.
        echo.
        echo Maven 설치 방법:
        echo 1. https://maven.apache.org/download.cgi 에서 다운로드
        echo 2. 압축 해제 후 C:\apache-maven 에 설치
        echo 3. 또는 IntelliJ IDEA의 내장 Maven 사용
        echo.
        echo IntelliJ 사용자의 경우:
        echo   - IntelliJ에서 프로젝트 열기
        echo   - Maven 창에서 package 실행
        echo   - 또는 터미널에서 직접 실행
        echo.
        pause
        exit /b 1
    )
)

echo [1/3] MySQL 데이터베이스 상태 확인 중...
echo ============================================
"C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe" -u ssafy -pssafy -e "USE ssafit; SELECT COUNT(*) as users FROM users; SELECT COUNT(*) as videos FROM videos;" 2>nul
if %ERRORLEVEL% NEQ 0 (
    echo ✗ MySQL 접속 실패. MySQL이 실행 중인지 확인하세요.
    echo.
    echo MySQL 서비스 시작: net start MySQL80
    echo 데이터베이스 생성: SSAFIT/backend/src/main/resources/schema.sql 실행
    echo.
    echo ℹ️ 참고: 장소 데이터는 Naver MAPS API를 통해 실시간으로 제공됩니다.
    pause
    exit /b 1
)
echo ✓ 데이터베이스 연결 성공
echo ℹ️ 장소 데이터는 실시간 API로 제공됩니다.
echo.

echo [2/3] 백엔드 서버 실행 중...
echo ============================================
cd SSAFIT\backend
if not exist "target\ssafit-1.0.0.jar" (
    echo 백엔드 빌드 중... (최초 1회, 시간이 걸릴 수 있습니다)
    call %MAVEN_CMD% clean package -DskipTests
    if %ERRORLEVEL% NEQ 0 (
        echo ✗ 백엔드 빌드 실패
        cd ..\..
        pause
        exit /b 1
    )
)
echo 백엔드 서버 시작...
start "SSAFIT Backend" cmd /k "java -jar target\ssafit-1.0.0.jar"
echo ✓ 백엔드 서버가 새 창에서 시작되었습니다.
echo.
cd ..\..

echo 백엔드 서버 초기화 대기 중... (10초)
timeout /t 10 /nobreak >nul

echo [3/3] 프론트엔드 서버 실행 중...
echo ============================================
cd SSAFIT\frontend
if not exist "node_modules" (
    echo 프론트엔드 의존성 설치 중... (최초 1회, 시간이 걸릴 수 있습니다)
    call npm install
    if %ERRORLEVEL% NEQ 0 (
        echo ✗ 프론트엔드 의존성 설치 실패
        cd ..\..
        pause
        exit /b 1
    )
)
echo 프론트엔드 서버 시작...
start "SSAFIT Frontend" cmd /k "npm run serve"
echo ✓ 프론트엔드 서버가 새 창에서 시작되었습니다.
echo.
cd ..\..

echo.
echo ============================================
echo 🎉 서버 실행 완료!
echo ============================================
echo.
echo 📍 접속 정보:
echo   - 백엔드:     http://localhost:8080
echo   - 프론트엔드:  http://localhost:5173
echo.
echo 📝 테스트 계정:
echo   - 관리자:     admin / 123qwe
echo   - 사용자 1:   user1 / user123
echo   - 사용자 2:   user2 / user123
echo.
echo ℹ️ 실시간 기능:
echo   - 장소 검색: Naver MAPS API (실시간)
echo   - AI 챗봇: GPT-5 API (실시간)
echo.
echo 💡 Tip: 브라우저에서 http://localhost:5173 접속
echo.
echo 🛑 서버 종료: 각 창을 닫거나 Ctrl+C
echo ============================================
echo.

timeout /t 5 /nobreak >nul
start http://localhost:5173

pause
