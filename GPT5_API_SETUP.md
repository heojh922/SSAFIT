# GPT-5 API 설정 가이드

## 문제 상황
401 Unauthorized 오류가 발생하는 경우, API 인증 설정이 올바르지 않습니다.

## gpt5.png Quick Example 확인 필요

### 1. API 엔드포인트 확인
gpt5.png 파일에서 다음 정보를 확인하세요:
- API URL (예: `https://api.ssafy.io/api/gpt` 또는 `https://api.openai.com/v1/chat/completions`)
- 헤더 이름 (예: `x-gms-key`, `X-GMS-KEY`, `Authorization`)
- 요청 형식

### 2. 현재 설정된 값
```
GMS_KEY: S14P02BC06-e5fe5bd0-d33b-4afd-9180-cdd54f523178
API_URL: https://api.openai.com/v1/chat/completions
Headers: 
  - x-gms-key: {GMS_KEY}
  - X-GMS-KEY: {GMS_KEY}
  - Authorization: Bearer {GMS_KEY}
```

### 3. 가능한 API 엔드포인트 옵션

#### 옵션 A: SSAFY 교육용 게이트웨이
```java
private static final String API_URL = "https://api.ssafy.io/api/gpt";
// 또는
private static final String API_URL = "https://gpt.ssafy.io/v1/chat/completions";
```

#### 옵션 B: 표준 OpenAI API
```java
private static final String API_URL = "https://api.openai.com/v1/chat/completions";
// 헤더: Authorization: Bearer {OPENAI_API_KEY}
```

#### 옵션 C: 커스텀 게이트웨이
```java
private static final String API_URL = "https://gms.ssafy.com/api/chat/completions";
// 헤더: x-gms-key: {GMS_KEY}
```

### 4. ChatGptService.java 수정 방법

**방법 1: gpt5.png의 정확한 URL로 변경**
```java
// ChatGptService.java 19번째 줄
private static final String API_URL = "{gpt5.png에 명시된 URL}";
```

**방법 2: 헤더 방식 변경**
```java
// ChatGptService.java 22-29번째 줄
public ChatGptService() {
    this.webClient = WebClient.builder()
            .baseUrl(API_URL)
            .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
            .defaultHeader("{gpt5.png에 명시된 헤더 이름}", GMS_KEY)
            .build();
}
```

### 5. 디버그 방법

백엔드 서버 재시작 후 콘솔 로그를 확인하세요:
```
=== GPT API 요청 시작 ===
URL: {사용중인 API URL}
GMS_KEY: S14P02BC06-e5fe5bd0...

=== GPT API 오류 ===
Status: 401 UNAUTHORIZED
Response Body: {에러 메시지}
```

### 6. gpt5.png 내용 확인 방법

Windows에서 이미지 열기:
```cmd
start gpt5.png
```

또는 프로젝트 폴더에서:
- `C:\Users\SSAFY\Desktop\SSAFIT\gpt5.png` 파일을 더블클릭하여 확인

### 7. 빠른 해결책

gpt5.png를 확인한 후, 다음 파일을 수정하세요:

**파일 위치:**
```
C:\Users\SSAFY\Desktop\SSAFIT\SSAFIT\backend\src\main\java\com\ssafy\ssafit\service\ChatGptService.java
```

**수정할 부분:**
- 19번째 줄: `API_URL` 값
- 24-28번째 줄: 헤더 설정

### 8. 테스트 요청 예시

Postman이나 curl로 직접 테스트:
```bash
curl -X POST {API_URL} \
  -H "Content-Type: application/json" \
  -H "x-gms-key: S14P02BC06-e5fe5bd0-d33b-4afd-9180-cdd54f523178" \
  -d '{
    "model": "gpt-4",
    "messages": [
      {"role": "user", "content": "Hello"}
    ]
  }'
```

### 9. 일반적인 오류 원인

1. **API URL이 틀린 경우**
   - OpenAI 표준 URL을 사용하는데 SSAFY 게이트웨이여야 하는 경우
   - 또는 그 반대

2. **헤더 이름이 틀린 경우**
   - `x-gms-key` vs `X-GMS-KEY` (대소문자 구분)
   - `Authorization: Bearer` vs `Authorization: GMS` 등

3. **GMS_KEY 형식이 틀린 경우**
   - Bearer 토큰이 필요한데 직접 키를 넣은 경우
   - 또는 그 반대

### 10. 지원 요청

위 방법으로 해결되지 않으면:
1. gpt5.png 파일의 스크린샷을 공유
2. 백엔드 콘솔의 에러 로그 전체를 공유
3. Quick Example 코드를 텍스트로 공유
