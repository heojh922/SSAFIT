# 네이버 API 설정 가이드

⚠️ **중요**: 이 프로젝트는 **두 가지 네이버 API**를 사용합니다!

1. **네이버 클라우드 플랫폼 MAPS API** (지도 표시, Reverse Geocoding)
2. **네이버 개발자 센터 검색 API** (지역 검색)

## 1. 네이버 클라우드 플랫폼 MAPS API 설정

### 1.1 네이버 클라우드 플랫폼 접속
1. [네이버 클라우드 플랫폼](https://console.naver.com/ncloud/dashboard) 접속
2. 네이버 계정으로 로그인

### 1.2 MAPS API 애플리케이션 등록
1. **Services** → **AI·NAVER API** → **NAVER Maps** 선택
2. **Application** 생성 또는 기존 애플리케이션 선택
3. **Application Key** 확인 (예: 4lkbigsegl)
4. 다음 API들 **모두 체크**:
   - ✅ **Dynamic Map** (지도 표시)
   - ✅ **Reverse Geocoding** ⭐ (좌표→주소 변환, 필수!)
   - (선택) Geocoding: 주소→좌표 변환 시 필요
5. **Web 서비스 URL** 등록:
   - `http://localhost:5173` (프론트엔드)
   - `http://localhost:8080` (백엔드)
6. 저장

### 1.3 MAPS API Key 확인
- **Application Key (ncpKeyId)** 복사 (예: 4lkbigsegl)
- 이 키는 프론트엔드에서 사용됨

## 2. 네이버 개발자 센터 검색 API 설정

### 2.1 네이버 개발자 센터 접속
1. [네이버 개발자 센터](https://developers.naver.com/main/) 접속
2. 네이버 계정으로 로그인 (네이버 클라우드와 동일 계정 사용 가능)

### 2.2 검색 API 애플리케이션 등록
1. 상단 메뉴에서 **Application** → **애플리케이션 등록** 클릭
2. **애플리케이션 이름**: SSAFIT 검색 (원하는 이름)
3. **사용 API**: 
   - ✅ **검색** 선택 ⭐ (지역 검색 API 사용, 필수!)
4. **비로그인 오픈 API 서비스 환경**:
   - **웹 서비스 URL**: `http://localhost:8080` 추가
   - 추가로 `http://localhost:5173` 도 추가
5. 등록 완료

### 2.3 검색 API Client ID와 Client Secret 확인
- 애플리케이션 등록 후 **Client ID**와 **Client Secret** 발급됨
- 이 값들을 복사해서 보관
- 예시:
  - Client ID: `abc123xyz789`
  - Client Secret: `ABC123XYZ789`

⚠️ **주의**: MAPS API Key와 검색 API Client ID는 다릅니다!

## 3. 백엔드 설정

### 3.1 application.properties 파일 수정

`SSAFIT/backend/src/main/resources/application.properties` 파일을 열고
**검색 API**의 Client ID와 Client Secret을 입력:

```properties
# Naver Search API Configuration (네이버 개발자 센터)
naver.client.id=검색API_Client_ID
naver.client.secret=검색API_Client_Secret
```

예시:
```properties
# Naver Search API Configuration
naver.client.id=abc123xyz789
naver.client.secret=ABC123XYZ789
```

⚠️ **주의**: 
- **검색 API의 Client ID/Secret**을 입력해야 합니다
- MAPS API Key(4lkbigsegl)가 아닙니다!

### 3.2 프론트엔드의 MAPS API Key 확인

`SSAFIT/frontend/src/views/Map.vue` 파일에서 MAPS API Key 확인:

```javascript
script.src = 'https://oapi.map.naver.com/openapi/v3/maps.js?ncpKeyId=4lkbigsegl&submodules=geocoder'
```

- `ncpKeyId` 부분에 네이버 클라우드 플랫폼의 MAPS API Key 입력
- 현재 예시: `4lkbigsegl`

## 4. 백엔드 빌드 및 실행

### 3.1 Maven 빌드
```bash
cd SSAFIT/backend
mvn clean install
```

### 4.2 백엔드 실행
```bash
mvn spring-boot:run
```

또는 루트 디렉토리에서:
```bash
start.bat
```

**백엔드 로그 확인**:
- "네이버 검색 API 호출" 로그 확인
- Client ID가 올바르게 출력되는지 확인
- 에러 발생 시 에러 메시지 확인

## 5. 프론트엔드 실행

```bash
cd SSAFIT/frontend
npm install
npm run dev
```

## 5. 프론트엔드 실행

```bash
cd SSAFIT/frontend
npm install
npm run dev
```

## 6. 기능 사용 방법

### 6.1 지도 페이지 접속
1. 브라우저에서 `http://localhost:5173` 접속
2. "지도(운동 장소 찾기)" 메뉴 클릭

### 6.2 위치 권한 허용
- 페이지 접속 시 "현재 위치를 사용하여 근처의 운동 장소를 찾으시겠습니까?" 메시지 표시
- **확인** 클릭 시 현재 위치 기반으로 지역이 자동 선택됨
- 브라우저에서 위치 권한 요청 시 **허용** 클릭

### 6.3 운동 장소 검색
1. **지역 선택**: 드롭다운에서 원하는 지역 선택 (위치 권한 허용 시 자동 선택됨)
2. **운동 종류 선택**: 헬스, 요가, 수영 등 원하는 운동 종류 선택
3. 선택 완료 시 자동으로 네이버 지도 검색 결과가 표시됨
   - 지도에 마커로 표시
   - 아래 장소 목록에 10개씩 표시

### 6.4 페이징
- 10개 이상의 결과가 있을 경우 "더 보기" 버튼 표시
- 버튼 클릭 시 다음 10개 결과 추가 로드

### 6.5 장소 상세 보기
- 장소 목록 카드 클릭 시 해당 장소로 지도 이동
- 마커 클릭 시 정보창 표시

## 7. 문제 해결

### 7.1 "위치 정보를 가져올 수 없습니다" 오류
**원인**: Reverse Geocoding API가 활성화되지 않음
**해결**:
1. 네이버 클라우드 플랫폼 콘솔 접속
2. AI·NAVER API → NAVER Maps 선택
3. 애플리케이션 선택 후 수정
4. **Reverse Geocoding** API 체크
5. 저장 후 페이지 새로고침

### 7.2 "장소 목록 (0개)" - 검색 결과 없음
**원인**: 네이버 개발자 센터의 검색 API 설정 문제
**해결**:
1. [네이버 개발자 센터](https://developers.naver.com/apps/#/list) 접속
2. 검색 API 애플리케이션 확인
3. **검색** API가 활성화되어 있는지 확인
4. Client ID와 Client Secret 복사
5. `application.properties`에 올바르게 입력했는지 확인
6. 백엔드 재시작 후 로그 확인:
   ```
   === 네이버 검색 API 호출 ===
   검색어: 서울특별시 헬스
   Client ID: abc123xyz789
   ```
7. 에러가 있다면 메시지 확인

**일반적인 검색 API 에러**:
- `401 Unauthorized`: Client ID/Secret이 잘못됨
- `403 Forbidden`: 웹 서비스 URL이 등록되지 않음
- `429 Too Many Requests`: API 호출 한도 초과

### 7.3 브라우저 위치 권한 문제
- 브라우저 설정에서 위치 권한이 허용되어 있는지 확인
- HTTPS가 아닌 localhost에서는 위치 정보가 작동함
- Chrome: 주소창 왼쪽 자물쇠/정보 아이콘 클릭 → 위치 → 허용

### 7.4 지도가 표시되지 않음
- 네이버 클라우드 플랫폼에서 **Dynamic Map** API가 활성화되어 있는지 확인
- MAPS API Client ID(ncpKeyId)가 올바른지 확인
- 브라우저 콘솔에서 오류 메시지 확인

## 8. API 사용량 제한

### 네이버 클라우드 플랫폼 MAPS API
- 무료: 월 100,000건
- 초과 시 유료 전환 필요

### 네이버 개발자 센터 검색 API
- 무료: 일 25,000건
- 초과 시 유료 전환 필요

## 9. 주요 기능 정리

✅ **페이지 접속 시 위치 권한 요청**
✅ **현재 위치 기반 지역 자동 선택**
✅ **실시간 네이버 지도 검색 연동**
✅ **10개씩 페이징 처리**
✅ **지도에 마커 표시**
✅ **장소 상세 정보 표시**

## 10. 체크리스트

설정이 제대로 되었는지 확인:

**네이버 클라우드 플랫폼 MAPS**:
- [ ] Dynamic Map API 활성화
- [ ] Reverse Geocoding API 활성화
- [ ] Web 서비스 URL에 localhost:5173, localhost:8080 등록
- [ ] MAPS API Key를 Map.vue에 입력

**네이버 개발자 센터 검색**:
- [ ] 검색 API 활성화
- [ ] 웹 서비스 URL에 localhost:8080, localhost:5173 등록
- [ ] Client ID/Secret을 application.properties에 입력

**테스트**:
- [ ] 위치 권한 허용 시 지역 자동 선택됨
- [ ] 운동 종류 선택 시 장소 목록이 표시됨
- [ ] 지도에 마커가 표시됨
- [ ] 백엔드 로그에서 API 호출 성공 확인

