# SSAFIT 🏋️‍♂️

> **YouTube 기반 운동 영상 추천 및 리뷰 서비스**  
> Spring Boot + Vue.js 풀스택 웹 애플리케이션

[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.1.5-brightgreen.svg)](https://spring.io/projects/spring-boot)
[![Vue.js](https://img.shields.io/badge/Vue.js-3.3.4-4FC08D.svg)](https://vuejs.org/)
[![MySQL](https://img.shields.io/badge/MySQL-8.0-blue.svg)](https://www.mysql.com/)
[![License](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)

## 📋 목차

- [프로젝트 소개](#-프로젝트-소개)
- [주요 기능](#-주요-기능)
- [**⚡ 빠른 시작 (원클릭 실행)**](#-빠른-시작-windows) ⭐
- [기술 스택](#-기술-스택)
- [시스템 아키텍처](#-시스템-아키텍처)
- [설치 및 실행 (수동)](#-설치-및-실행)
- [API 문서](#-api-문서)
- [프로젝트 구조](#-프로젝트-구조)
- [데이터베이스 스키마](#-데이터베이스-스키마)
- [화면 구성](#-화면-구성)
- [개발 팀](#-개발-팀)

## 🎯 프로젝트 소개

SSAFIT은 YouTube 운동 영상을 기반으로 한 **운동 추천 및 리뷰 서비스**입니다.  
사용자는 운동 부위별로 영상을 검색하고, 리뷰를 작성하며, 자신만의 운동 일정을 관리할 수 있습니다.

### 개발 배경
- 집에서 운동하는 '홈트족' 증가
- YouTube 운동 영상의 폭발적 증가
- 체계적인 운동 영상 관리 및 추천 시스템의 필요성

### 프로젝트 목표
- RESTful API 기반 백엔드 개발
- SPA(Single Page Application) 프론트엔드 구현
- 완전한 CRUD 기능 구현
- 사용자 친화적인 UI/UX 제공

## ⚡ 빠른 시작 (Windows)

### 🚀 원클릭 실행 (가장 간단한 방법!)

```bash
# 프로젝트 루트 폴더에서 실행
start.bat
```

**이 명령어 하나로:**
- ✅ MySQL 데이터베이스 연결 자동 확인
- ✅ 백엔드 서버 자동 빌드 및 실행 (최초 실행 시 Maven 빌드)
- ✅ 프론트엔드 서버 자동 실행 (최초 실행 시 npm install)
- ✅ 브라우저 자동 실행 (http://localhost:5173)

**필수 요구사항:**
- Java 17 이상 설치
- Node.js 16 이상 설치
- MySQL 8.0 설치 및 실행 (사용자: ssafy, 비밀번호: ssafy)
- Maven 설치 (선택사항: Maven이 없으면 `install-maven.ps1` 실행)

**처음 실행하는 경우:**
1. MySQL 서비스 시작: `net start MySQL80`
2. MySQL에서 `SSAFIT/backend/src/main/resources/schema.sql` 파일을 실행하여 데이터베이스를 생성합니다
3. (선택) Maven이 설치되지 않은 경우: PowerShell에서 `.\install-maven.ps1` 실행
4. 프로젝트 루트 폴더에서 `start.bat`를 실행합니다

> 💡 **Tip**: 서버가 실행되면 백엔드와 프론트엔드가 각각 별도 창에서 실행됩니다. 종료하려면 각 창을 닫거나 Ctrl+C를 누르세요.

---

## ✨ 주요 기능

### 🎥 영상 관리
- ✅ YouTube 영상 검색 및 등록
- ✅ 부위별 영상 분류 (전신, 상체, 하체, 복부)
- ✅ 키워드 기반 영상 검색
- ✅ 인기순/최신순 정렬
- ✅ YouTube 영상 임베드 재생

### 👤 회원 관리
- ✅ 회원 가입 / 로그인 / 로그아웃
- ✅ 프로필 조회 및 수정
- ✅ 세션 기반 인증
- ✅ 회원 정보 관리

### ⭐ 리뷰 시스템
- ✅ 영상별 리뷰 작성
- ✅ 평점 시스템 (1-5점)
- ✅ 리뷰 수정 / 삭제
- ✅ 사용자별 리뷰 조회

### 📅 운동 일정 관리
- ✅ 개인 운동 일정 등록
- ✅ 달력 기반 일정 관리
- ✅ 일정 완료 체크

### 🗺️ 운동 장소 정보
- ✅ 주변 운동 시설 검색
- ✅ 장소 정보 등록 및 공유

### 🤖 AI 챗봇 비서 (NEW!)
- ✅ GPT-5 기반 AI 운동 비서
- ✅ 운동 추천 및 상담
- ✅ 자연어 기반 장소 검색 ("우리집 근처 수영장 찾아줘")
- ✅ 자동 스케줄 추가 ("내일 수영 60분 추가해줘")
- ✅ 페이지 자동 이동 및 기능 실행
- ✅ 24/7 실시간 대화형 인터페이스

## 🛠 기술 스택

### Backend
- **Framework:** Spring Boot 3.1.5
- **Language:** Java 17
- **ORM:** Spring Data JPA / Hibernate
- **Database:** MySQL 8.0
- **Build Tool:** Maven
- **API:** RESTful API

### Frontend
- **Framework:** Vue.js 3.3.4
- **Router:** Vue Router 4
- **HTTP Client:** Axios
- **UI Library:** Bootstrap 5
- **Build Tool:** Vue CLI

### Development Tools
- **IDE:** IntelliJ IDEA, VS Code
- **API Testing:** Postman
- **Version Control:** Git / GitHub
- **Database Tool:** MySQL Workbench

## 🏗 시스템 아키텍처

```
┌─────────────────┐      HTTP/REST API      ┌──────────────────┐
│                 │ ◄──────────────────────► │                  │
│   Vue.js SPA    │                          │  Spring Boot     │
│   (Frontend)    │                          │  (Backend)       │
│   Port: 5173    │                          │  Port: 8080      │
│                 │                          │                  │
└─────────────────┘                          └────────┬─────────┘
                                                      │
                                                      │ JPA/Hibernate
                                                      │
                                             ┌────────▼─────────┐
                                             │                  │
                                             │  MySQL Database  │
                                             │  Port: 3306      │
                                             │                  │
                                             └──────────────────┘
```

### 계층 구조 (Backend)
```
Controller Layer  ──►  Service Layer  ──►  Repository Layer  ──►  Database
    (REST API)         (Business Logic)      (Data Access)         (MySQL)
```

## 🚀 설치 및 실행

### 🎯 빠른 시작 (Windows)

**가장 간단한 방법: 원클릭 실행** ⚡
```bash
# SSAFIT 폴더에서 실행
start_once.bat
```
- 모든 서비스(DB/백엔드/프론트엔드)를 자동으로 실행
- 브라우저 자동 실행
- 별도 설정 불필요

---

### 사전 요구사항
- **Java:** JDK 17 이상
- **Node.js:** 16.x 이상 (현재 v24.x 호환)
- **MySQL:** 8.0 이상 (사용자: ssafy, 비밀번호: ssafy)
- **Maven:** 자동 설치됨 (`start_once.bat` 실행 시)

> **참고**: `start_once.bat`를 사용하면 Maven이 자동으로 설치되고 모든 서비스가 실행됩니다.

### 1️⃣ 프로젝트 클론
```bash
git clone https://github.com/SSAFITD3/SSAFIT.git
cd SSAFIT/SSAFIT
```

### 2️⃣ 데이터베이스 설정
```bash
# MySQL 접속 (사용자: ssafy, 비밀번호: ssafy)
mysql -u ssafy -p

# 스키마 파일 실행
source backend/src/main/resources/schema.sql
```

또는 MySQL Workbench에서 `schema.sql` 파일을 직접 실행

### 3️⃣ 백엔드 실행

**방법 1: Maven 명령어**
```bash
cd backend
mvn clean install
mvn spring-boot:run
```

**방법 2: IDE에서 실행 (Maven이 없는 경우)**
- IntelliJ IDEA 또는 Eclipse에서 `backend` 폴더를 엽니다
- `src/main/java/com/ssafy/ssafit/SsafitApplication.java` 파일을 실행합니다

백엔드 실행 확인: http://localhost:8080/api

### 4️⃣ 프론트엔드 실행

**PowerShell 실행 정책 설정 (Windows, 최초 1회)**
```powershell
Set-ExecutionPolicy -Scope Process -ExecutionPolicy Bypass
```

**프론트엔드 서버 실행**
```bash
cd frontend

# 의존성 설치 (최초 1회)
npm install

# 개발 서버 실행 - 방법 1
npm run serve

# 개발 서버 실행 - 방법 2 (PowerShell 정책 문제가 있는 경우)
node node_modules/@vue/cli-service/bin/vue-cli-service.js serve
```

프론트엔드 접속: http://localhost:5173

## 📡 API 문서

### Base URL
```
http://localhost:8080/api
```

### 테스트 계정
| 구분 | 아이디 | 비밀번호 | 설명 |
|------|--------|----------|------|
| 관리자 | admin | 123qwe | 관리자 계정 |
| 일반 사용자 | user1 | user123 | 일반 사용자 1 |
| 일반 사용자 | user2 | user123 | 일반 사용자 2 |

### User API
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/users` | 전체 회원 조회 |
| GET | `/users/{id}` | 회원 상세 조회 |
| GET | `/users/username/{username}` | 아이디로 회원 조회 |
| POST | `/users/signup` | 회원 가입 |
| POST | `/users/login` | 로그인 |
| POST | `/users/logout` | 로그아웃 |
| GET | `/users/session` | 세션 확인 |
| GET | `/users/profile/me` | 내 프로필 조회 |
| PUT | `/users/{id}` | 회원 정보 수정 |
| DELETE | `/users/{id}` | 회원 탈퇴 |

### Video API
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/videos` | 전체 영상 조회 |
| GET | `/videos/{id}` | 영상 상세 조회 |
| GET | `/videos/part/{part}` | 부위별 영상 조회 |
| GET | `/videos/search?keyword=` | 키워드 검색 |
| GET | `/videos/popular` | 인기 영상 조회 |
| POST | `/videos` | 영상 등록 |
| PUT | `/videos/{id}` | 영상 수정 |
| DELETE | `/videos/{id}` | 영상 삭제 |

### Review API
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/reviews` | 전체 리뷰 조회 |
| GET | `/reviews/{id}` | 리뷰 상세 조회 |
| GET | `/reviews/video/{videoId}` | 영상별 리뷰 조회 |
| POST | `/reviews` | 리뷰 작성 |
| PUT | `/reviews/{id}` | 리뷰 수정 |
| DELETE | `/reviews/{id}` | 리뷰 삭제 |

### Schedule API
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/schedules` | 전체 일정 조회 |
| GET | `/schedules/user/{userId}` | 사용자별 일정 조회 |
| POST | `/schedules` | 일정 등록 |
| PUT | `/schedules/{id}` | 일정 수정 |
| DELETE | `/schedules/{id}` | 일정 삭제 |

### Place API
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/places` | 운동 장소 조회 |
| POST | `/places` | 장소 등록 |

**총 API 엔드포인트: 29개**

## 📂 프로젝트 구조

### Backend
```
backend/
├── src/main/java/com/ssafy/ssafit/
│   ├── SsafitApplication.java              # 메인 애플리케이션
│   ├── config/
│   │   ├── WebConfig.java                  # CORS 설정
│   │   └── DataInitializer.java            # 초기 데이터 로드
│   ├── controller/
│   │   ├── UserController.java             # 회원 API
│   │   ├── VideoController.java            # 영상 API
│   │   ├── ReviewController.java           # 리뷰 API
│   │   ├── ScheduleController.java         # 일정 API
│   │   └── PlaceController.java            # 장소 API
│   ├── model/
│   │   ├── dto/                            # 데이터 전송 객체
│   │   │   ├── UserDto.java
│   │   │   ├── VideoDto.java
│   │   │   ├── ReviewDto.java
│   │   │   ├── ScheduleDto.java
│   │   │   ├── PlaceDto.java
│   │   │   └── LoginDto.java
│   │   ├── entity/                         # JPA 엔티티
│   │   │   ├── User.java
│   │   │   ├── Video.java
│   │   │   ├── Review.java
│   │   │   ├── Schedule.java
│   │   │   └── Place.java
│   │   └── repository/                     # 데이터 액세스
│   │       ├── UserRepository.java
│   │       ├── VideoRepository.java
│   │       ├── ReviewRepository.java
│   │       ├── ScheduleRepository.java
│   │       └── PlaceRepository.java
│   └── service/                            # 비즈니스 로직
│       ├── UserService.java
│       ├── VideoService.java
│       ├── ReviewService.java
│       ├── ScheduleService.java
│       └── PlaceService.java
└── src/main/resources/
    ├── application.properties              # 애플리케이션 설정
    ├── schema.sql                          # DB 스키마
    └── videos.json                         # 영상 초기 데이터
```

### Frontend
```
frontend/
├── public/
│   └── index.html                          # HTML 템플릿
├── src/
│   ├── App.vue                             # 루트 컴포넌트
│   ├── main.js                             # 애플리케이션 진입점
│   ├── router/
│   │   └── index.js                        # 라우팅 설정
│   ├── services/
│   │   └── api.js                          # API 서비스 모듈
│   └── views/                              # 페이지 컴포넌트
│       ├── Home.vue                        # 메인 홈
│       ├── Auth.vue                        # 로그인/회원가입
│       ├── VideoList.vue                   # 영상 목록
│       ├── VideoDetail.vue                 # 영상 상세
│       ├── ReviewManagement.vue            # 리뷰 관리
│       ├── UserList.vue                    # 회원 목록
│       ├── UserProfile.vue                 # 내 프로필
│       ├── PublicProfile.vue               # 공개 프로필
│       ├── MySettings.vue                  # 설정
│       ├── Schedule.vue                    # 운동 일정
│       └── Map.vue                         # 장소 지도
├── package.json                            # 의존성 관리
├── vue.config.js                           # Vue 설정
└── jsconfig.json                           # JavaScript 설정
```

## 💾 데이터베이스 스키마

### ERD 개요
```
┌─────────┐       ┌──────────┐       ┌─────────┐
│  User   │       │  Review  │       │  Video  │
│─────────│       │──────────│       │─────────│
│ id (PK) │◄──┐   │ id (PK)  │   ┌──►│ id (PK) │
│ username│   └───│ user_id  │   │   │youtube_id│
│ password│       │ video_id │───┘   │ title   │
│ email   │       │ rating   │       │ part    │
│ nickname│       │ content  │       │ duration│
└─────────┘       └──────────┘       └─────────┘
     │                                      │
     │            ┌──────────┐              │
     │            │ Schedule │              │
     │            │──────────│              │
     └───────────►│ user_id  │              │
                  │ video_id │◄─────────────┘
                  │ date     │
                  └──────────┘
```

### 주요 테이블

#### Users (회원)
- `id`: 회원 고유 ID (PK)
- `username`: 로그인 아이디 (UNIQUE)
- `password`: 비밀번호
- `email`: 이메일 (UNIQUE)
- `nickname`: 닉네임
- `phone`: 전화번호
- `profile_image`: 프로필 이미지 URL
- `created_at`, `updated_at`: 생성/수정 시간

#### Videos (영상)
- `id`: 영상 고유 ID (PK)
- `youtube_id`: YouTube 영상 ID (UNIQUE)
- `title`: 영상 제목
- `description`: 영상 설명
- `channel_name`: 채널명
- `part`: 운동 부위 (전신/상체/하체/복부)
- `duration`: 영상 길이 (초)
- `view_count`: 조회수
- `like_count`: 좋아요 수

#### Reviews (리뷰)
- `id`: 리뷰 고유 ID (PK)
- `video_id`: 영상 ID (FK)
- `user_id`: 작성자 ID (FK)
- `rating`: 평점 (1-5)
- `title`: 리뷰 제목
- `content`: 리뷰 내용

#### Schedules (운동 일정)
- `id`: 일정 고유 ID (PK)
- `user_id`: 사용자 ID (FK)
- `video_id`: 영상 ID (FK)
- `schedule_date`: 운동 날짜
- `completed`: 완료 여부

#### Places (운동 장소)
- `id`: 장소 고유 ID (PK)
- `name`: 장소명
- `address`: 주소
- `latitude`, `longitude`: 위도/경도

## 🖥 화면 구성

### 주요 페이지

| 페이지 | 라우트 | 설명 |
|--------|--------|------|
| 홈 | `/` | 메인 페이지, 서비스 소개 |
| 로그인/가입 | `/auth` | 회원 인증 페이지 |
| 영상 목록 | `/videos` | 운동 영상 목록 및 검색 |
| 영상 상세 | `/videos/:id` | YouTube 영상 재생 및 리뷰 |
| 리뷰 관리 | `/reviews` | 내가 작성한 리뷰 관리 |
| 회원 목록 | `/users` | 전체 회원 목록 (관리자) |
| 내 프로필 | `/profile` | 내 정보 조회/수정 |
| 공개 프로필 | `/profile/:id` | 다른 사용자 프로필 |
| 설정 | `/settings` | 계정 설정 |
| 운동 일정 | `/schedule` | 달력 기반 일정 관리 |
| 운동 장소 | `/map` | 지도 기반 장소 검색 |

### 주요 기능 화면

#### 1. 영상 검색 및 필터링
- 부위별 필터 (전신/상체/하체/복부)
- 키워드 검색
- 정렬 (인기순/최신순)

#### 2. 영상 상세 페이지
- YouTube 영상 임베드 재생
- 영상 정보 표시
- 리뷰 목록 및 작성
- 평점 시스템

#### 3. 회원 관리
- 회원 가입/로그인
- 프로필 수정
- 비밀번호 변경

## 📊 프로젝트 통계

| 구분 | 수량 |
|------|------|
| 백엔드 Java 파일 | 25개 |
| 프론트엔드 Vue 파일 | 12개 |
| 데이터베이스 테이블 | 5개 |
| REST API 엔드포인트 | 29개 |
| 총 코드 라인 | ~3,500줄 |

## 🧪 API 테스트 방법

### 테스트 도구
- **Postman** (권장)
- **Thunder Client** (VS Code Extension)
- **cURL** 명령어
- **브라우저** (GET 요청만 가능)

### 빠른 테스트 예시

**모든 영상 조회:**
```bash
curl http://localhost:8080/api/videos
```

**영상 등록:**
```bash
curl -X POST http://localhost:8080/api/videos \
  -H "Content-Type: application/json" \
  -d '{
    "youtubeId": "test123",
    "title": "테스트 영상",
    "bodyPart": "전신",
    "channelName": "테스트 채널"
  }'
```

**리뷰 작성:**
```bash
curl -X POST http://localhost:8080/api/reviews \
  -H "Content-Type: application/json" \
  -d '{
    "videoId": 1,
    "userId": 1,
    "rating": 5,
    "content": "좋은 영상입니다!"
  }'
```

## 🎓 학습 내용

본 프로젝트를 통해 다음 기술을 학습하고 적용했습니다:

### Backend
- ✅ Spring Boot 기반 RESTful API 개발
- ✅ Spring Data JPA를 이용한 ORM
- ✅ 계층형 아키텍처 설계 (Controller-Service-Repository)
- ✅ DTO 패턴 적용
- ✅ CORS 설정 및 보안
- ✅ 세션 기반 인증

### Frontend
- ✅ Vue.js 3 Composition API
- ✅ Vue Router를 이용한 SPA 구현
- ✅ Axios를 이용한 비동기 HTTP 통신
- ✅ Bootstrap 5를 이용한 반응형 UI
- ✅ 컴포넌트 기반 설계

### Database
- ✅ MySQL 데이터베이스 설계
- ✅ 테이블 관계 설정 (1:N, N:1)
- ✅ 인덱스 최적화
- ✅ 외래키 제약조건 및 Cascade

### DevOps
- ✅ Git 버전 관리
- ✅ Maven 빌드 도구
- ✅ 환경 설정 관리

## 🔮 향후 개선 계획

### Phase 1 - 보안 강화
- [ ] JWT 토큰 기반 인증/인가
- [ ] 비밀번호 암호화 (BCrypt)
- [ ] HTTPS 적용

### Phase 2 - 기능 확장
- [ ] 파일 업로드 (프로필 이미지)
- [ ] 페이징 처리
- [ ] 검색 기능 고도화 (Elasticsearch)
- [ ] 소셜 로그인 (Google, Kakao)

### Phase 3 - 사용자 경험 개선
- [ ] AI 기반 맞춤 영상 추천
- [ ] 실시간 알림 (WebSocket)
- [ ] 소셜 기능 (팔로우/팔로잉)
- [ ] 댓글 및 좋아요 기능

### Phase 4 - 성능 최적화
- [ ] Redis 캐싱
- [ ] CDN 적용
- [ ] 이미지 최적화
- [ ] 데이터베이스 쿼리 최적화

### Phase 5 - 배포
- [ ] Docker 컨테이너화
- [ ] CI/CD 파이프라인 구축
- [ ] AWS/Azure 클라우드 배포
- [ ] 모니터링 시스템 구축

## 👥 개발 팀

**SSAFY D3 팀**

### 역할 분담
- **백엔드 개발**: Spring Boot API 개발, 데이터베이스 설계
- **프론트엔드 개발**: Vue.js SPA 개발, UI/UX 디자인
- **통합 및 테스트**: API 연동, 통합 테스트

## 📄 라이선스

이 프로젝트는 MIT 라이선스 하에 배포됩니다.

## 📞 문의

프로젝트에 대한 문의사항이 있으시면 이슈를 등록해주세요.

---

**Made with ❤️ by SSAFY D3 Team**