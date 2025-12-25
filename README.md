# SSAFIT 🏋️‍♂️

> **YouTube 기반 운동 영상 추천 및 리뷰 서비스**  
> Spring Boot + Vue.js 풀스택 웹 애플리케이션

[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.5.0-brightgreen.svg)](https://spring.io/projects/spring-boot)
[![Vue.js](https://img.shields.io/badge/Vue.js-3.3.4-4FC08D.svg)](https://vuejs.org/)
[![MySQL](https://img.shields.io/badge/MySQL-8.0-blue.svg)](https://www.mysql.com/)
[![License](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)

---

## 📋 목차

- [프로젝트 소개](#-프로젝트-소개)
- [주요 기능](#-주요-기능)
- [기술 스택](#-기술-스택)
- [시스템 아키텍처](#-시스템-아키텍처)
- [프로젝트 구조](#-프로젝트-구조)
- [설치 및 실행](#-설치-및-실행)
- [API 문서](#-api-문서)
- [데이터베이스 스키마](#-데이터베이스-스키마)
- [외부 API 설정](#-외부-api-설정)
- [화면 구성](#-화면-구성)

---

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
- AI 기반 개인화 운동 추천 시스템
- 사용자 친화적인 UI/UX 제공

---

## ✨ 주요 기능

### 🎥 영상 관리
| 기능 | 설명 |
|------|------|
| YouTube 영상 검색 | YouTube Data API를 통한 실시간 영상 검색 |
| 부위별 분류 | 전신, 상체, 하체, 복부 등 부위별 영상 분류 |
| 키워드 검색 | 운동명, 채널명 기반 검색 |
| 영상 정렬 | 인기순, 최신순, 조회수순 정렬 |
| 찜하기 | 관심 영상 저장 및 관리 |

### 👤 회원 관리
| 기능 | 설명 |
|------|------|
| 회원가입/로그인 | 세션 기반 인증 시스템 |
| 프로필 관리 | 닉네임, 프로필 이미지, 신체 정보 관리 |
| 신체 정보 | 키, 몸무게, 나이, 성별 입력 및 BMI 자동 계산 |
| 관리자 기능 | 회원 목록 조회 및 관리 (ADMIN 권한) |

### ⭐ 리뷰 시스템
| 기능 | 설명 |
|------|------|
| 리뷰 작성 | 영상별 리뷰 및 평점(1-5점) 등록 |
| 리뷰 관리 | 내가 작성한 리뷰 수정/삭제 |
| 평점 통계 | 영상별 평균 평점 및 리뷰 수 표시 |

### 📅 운동 스케줄 관리
| 기능 | 설명 |
|------|------|
| 일정 등록 | 날짜, 운동 종류, 운동 부위, 시간 설정 |
| 달력 뷰 | 월간/주간 캘린더로 일정 확인 |
| 완료 체크 | 운동 완료 상태 토글 |
| 운동 통계 | 운동 기록 기반 분석 및 시각화 |

### 🗺️ 운동 시설 검색 (네이버 API 연동)
| 기능 | 설명 |
|------|------|
| 지도 표시 | 네이버 지도 API를 통한 지도 렌더링 |
| 시설 검색 | 헬스장, 수영장, 요가 등 운동 시설 검색 |
| 현재 위치 | GPS 기반 현재 위치 주변 시설 검색 |
| 상세 정보 | 시설명, 주소, 전화번호, 영업시간 표시 |

### 🤖 AI 챗봇 비서 (GPT 기반)
| 기능 | 설명 |
|------|------|
| 운동 추천 | 사용자 신체 정보 기반 맞춤 운동 추천 |
| 자연어 검색 | "우리집 근처 헬스장 찾아줘" → 지도 페이지 이동 |
| 스케줄 추가 | "내일 수영 60분 추가해줘" → 자동 일정 등록 |
| 스케줄 삭제 | "오늘 수영 취소해줘" → 자동 일정 삭제 |
| 종합 분석 리포트 | BMI 분석, 운동 추천, 신체 밸런스 시각화 |

### 💬 커뮤니티
| 기능 | 설명 |
|------|------|
| 게시글 작성 | 운동 관련 정보 공유 |
| 댓글 시스템 | 게시글별 댓글 작성/삭제 |
| 게시글 검색 | 제목, 내용 기반 검색 |

---

## 🛠 기술 스택

### Backend
| 기술 | 버전 | 설명 |
|------|------|------|
| Spring Boot | 3.5.0 | 메인 프레임워크 |
| Java | 17 | 프로그래밍 언어 |
| Spring Data JPA | - | ORM (Hibernate) |
| Spring WebFlux | - | WebClient (외부 API 호출) |
| MySQL | 8.0 | 관계형 데이터베이스 |
| Maven | - | 빌드 도구 |

### Frontend
| 기술 | 버전 | 설명 |
|------|------|------|
| Vue.js | 3.3.4 | 프론트엔드 프레임워크 |
| Vue Router | 4.2.4 | SPA 라우팅 |
| Pinia | 3.0.4 | 상태 관리 |
| Axios | 1.5.0 | HTTP 클라이언트 |
| Bootstrap | 5.3.2 | UI 프레임워크 |
| Vue CLI | 5.0.8 | 프로젝트 빌드 도구 |

### External APIs
| API | 용도 |
|-----|------|
| YouTube Data API v3 | 운동 영상 검색 |
| 네이버 클라우드 MAPS API | 지도 표시, Reverse Geocoding |
| 네이버 개발자 검색 API | 지역 검색 (운동 시설) |
| OpenAI GPT API (SSAFY GMS) | AI 챗봇 |

---

## 🏗 시스템 아키텍처

```
┌─────────────────────────────────────────────────────────────────────────┐
│                              Client (Browser)                            │
└─────────────────────────────────────────────────────────────────────────┘
                                      │
                                      ▼
┌─────────────────────────────────────────────────────────────────────────┐
│                        Vue.js SPA (Port: 5173)                           │
│  ┌──────────┐ ┌──────────┐ ┌──────────┐ ┌──────────┐ ┌──────────┐       │
│  │   Home   │ │  Videos  │ │ Schedule │ │    Map   │ │  ChatBot │       │
│  └──────────┘ └──────────┘ └──────────┘ └──────────┘ └──────────┘       │
│  ┌──────────────────────────────────────────────────────────────┐       │
│  │  Pinia Store (auth, video, review, user)                     │       │
│  └──────────────────────────────────────────────────────────────┘       │
└─────────────────────────────────────────────────────────────────────────┘
                                      │ HTTP/REST API
                                      ▼
┌─────────────────────────────────────────────────────────────────────────┐
│                    Spring Boot Backend (Port: 8080)                      │
│  ┌──────────────────────────────────────────────────────────────┐       │
│  │  Controllers                                                  │       │
│  │  ├─ UserController      ├─ VideoController                   │       │
│  │  ├─ ReviewController    ├─ ScheduleController                │       │
│  │  ├─ PlaceController     ├─ WishlistController                │       │
│  │  ├─ PostController      ├─ CommentController                 │       │
│  │  └─ ChatGptController                                         │       │
│  └──────────────────────────────────────────────────────────────┘       │
│  ┌──────────────────────────────────────────────────────────────┐       │
│  │  Services                                                     │       │
│  │  ├─ UserService         ├─ VideoService                      │       │
│  │  ├─ ReviewService       ├─ ScheduleService                   │       │
│  │  ├─ PlaceService        ├─ WishlistService                   │       │
│  │  ├─ PostService         ├─ CommentService                    │       │
│  │  ├─ ChatGptService      └─ YouTubeApiService                 │       │
│  └──────────────────────────────────────────────────────────────┘       │
│  ┌──────────────────────────────────────────────────────────────┐       │
│  │  JPA Repositories (Spring Data JPA)                          │       │
│  └──────────────────────────────────────────────────────────────┘       │
└─────────────────────────────────────────────────────────────────────────┘
          │                           │                          │
          ▼                           ▼                          ▼
┌──────────────────┐     ┌──────────────────┐      ┌──────────────────┐
│  MySQL Database  │     │  YouTube API     │      │  Naver API       │
│  (Port: 3306)    │     │  OpenAI GPT API  │      │  (Maps + Search) │
└──────────────────┘     └──────────────────┘      └──────────────────┘
```

---

## 📁 프로젝트 구조

```
SSAFIT/
├── README.md
├── start.bat                    # 원클릭 실행 스크립트
├── install_maven.bat            # Maven 설치 스크립트
│
└── SSAFIT/
    ├── backend/                 # Spring Boot 백엔드
    │   ├── pom.xml              # Maven 설정
    │   └── src/
    │       └── main/
    │           ├── java/com/ssafy/ssafit/
    │           │   ├── SsafitApplication.java
    │           │   ├── config/
    │           │   │   ├── WebConfig.java        # CORS 설정
    │           │   │   └── DataInitializer.java  # 초기 데이터 로드
    │           │   ├── controller/
    │           │   │   ├── UserController.java
    │           │   │   ├── VideoController.java
    │           │   │   ├── ReviewController.java
    │           │   │   ├── ScheduleController.java
    │           │   │   ├── PlaceController.java
    │           │   │   ├── WishlistController.java
    │           │   │   ├── PostController.java
    │           │   │   ├── CommentController.java
    │           │   │   └── ChatGptController.java
    │           │   ├── service/
    │           │   │   ├── UserService.java
    │           │   │   ├── VideoService.java
    │           │   │   ├── ReviewService.java
    │           │   │   ├── ScheduleService.java
    │           │   │   ├── PlaceService.java
    │           │   │   ├── WishlistService.java
    │           │   │   ├── PostService.java
    │           │   │   ├── CommentService.java
    │           │   │   ├── ChatGptService.java
    │           │   │   └── YouTubeApiService.java
    │           │   └── model/
    │           │       ├── entity/              # JPA 엔티티
    │           │       │   ├── User.java
    │           │       │   ├── Video.java
    │           │       │   ├── Review.java
    │           │       │   ├── Schedule.java
    │           │       │   ├── Place.java
    │           │       │   ├── Wishlist.java
    │           │       │   ├── Post.java
    │           │       │   └── Comment.java
    │           │       ├── dto/                 # 데이터 전송 객체
    │           │       └── repository/          # JPA 리포지토리
    │           └── resources/
    │               ├── application.properties   # 서버 설정
    │               ├── schema.sql               # DB 스키마
    │               └── youtube.json             # 초기 영상 데이터
    │
    └── frontend/                # Vue.js 프론트엔드
        ├── package.json
        ├── vue.config.js
        ├── public/
        │   └── index.html
        └── src/
            ├── App.vue
            ├── main.js
            ├── assets/
            │   └── css/style.css
            ├── components/
            │   └── ChatBot.vue           # AI 챗봇 컴포넌트
            ├── constants/
            │   └── exercises.js          # 운동 종류 상수
            ├── router/
            │   └── index.js              # 라우터 설정
            ├── services/
            │   └── api.js                # API 호출 모듈
            ├── stores/
            │   ├── auth.js               # 인증 상태 관리
            │   ├── user.js
            │   ├── video.js
            │   └── review.js
            └── views/
                ├── Home.vue              # 메인 페이지
                ├── Auth.vue              # 로그인/회원가입
                ├── VideoList.vue         # 영상 목록
                ├── VideoDetail.vue       # 영상 상세
                ├── Schedule.vue          # 운동 일정
                ├── WorkoutStats.vue      # 운동 통계 (AI 리포트)
                ├── Map.vue               # 운동 시설 지도
                ├── Community.vue         # 커뮤니티
                ├── PostCreate.vue        # 게시글 작성
                ├── PostDetail.vue        # 게시글 상세
                ├── UserProfile.vue       # 내 프로필
                ├── PublicProfile.vue     # 공개 프로필
                ├── MySettings.vue        # 설정
                ├── UserList.vue          # 회원 목록 (관리자)
                └── ReviewManagement.vue  # 리뷰 관리
```

---

## 🚀 설치 및 실행

### 필수 요구사항
- **Java 17** 이상
- **Node.js 16** 이상
- **MySQL 8.0**
- **Maven** (선택: `install_maven.bat`으로 자동 설치 가능)

### 1. 데이터베이스 설정

```sql
-- MySQL 접속 후 실행
CREATE DATABASE ssafit CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE USER 'ssafy'@'localhost' IDENTIFIED BY 'ssafy';
GRANT ALL PRIVILEGES ON ssafit.* TO 'ssafy'@'localhost';
FLUSH PRIVILEGES;

-- 스키마 생성 (SSAFIT/backend/src/main/resources/schema.sql 실행)
USE ssafit;
SOURCE schema.sql;
```

### 2. 원클릭 실행 (권장)

```bash
# 프로젝트 루트 폴더에서 실행
start.bat
```

**자동 실행 내용:**
- ✅ MySQL 연결 확인
- ✅ 백엔드 빌드 및 실행 (port: 8080)
- ✅ 프론트엔드 실행 (port: 5173)
- ✅ 브라우저 자동 실행

### 3. 수동 실행

**백엔드 실행:**
```bash
cd SSAFIT/backend
mvn clean install
mvn spring-boot:run
```

**프론트엔드 실행:**
```bash
cd SSAFIT/frontend
npm install
npm run serve
```

### 4. 접속 URL
- **프론트엔드:** http://localhost:5173
- **백엔드 API:** http://localhost:8080/api
- **테스트 계정:**
  - 관리자: `admin` / `123qwe`
  - 일반 사용자: `user1` / `user123`

---

## 📡 API 문서

### 기본 URL
```
http://localhost:8080/api
```

### 주요 엔드포인트

#### 사용자 (Users)
| Method | Endpoint | 설명 |
|--------|----------|------|
| POST | `/users/register` | 회원가입 |
| POST | `/users/login` | 로그인 |
| POST | `/users/logout` | 로그아웃 |
| GET | `/users/session` | 세션 확인 |
| GET | `/users/profile/me` | 내 프로필 조회 |
| PUT | `/users/profile` | 프로필 수정 |
| GET | `/users` | 회원 목록 (관리자) |

#### 영상 (Videos)
| Method | Endpoint | 설명 |
|--------|----------|------|
| GET | `/videos` | 영상 목록 |
| GET | `/videos/{id}` | 영상 상세 |
| GET | `/videos/search?keyword=` | 영상 검색 |
| GET | `/videos/part/{part}` | 부위별 영상 |
| POST | `/videos` | 영상 등록 |
| DELETE | `/videos/{id}` | 영상 삭제 |

#### 리뷰 (Reviews)
| Method | Endpoint | 설명 |
|--------|----------|------|
| GET | `/reviews/video/{videoId}` | 영상별 리뷰 |
| GET | `/reviews/user/{userId}` | 사용자별 리뷰 |
| POST | `/reviews` | 리뷰 작성 |
| PUT | `/reviews/{id}` | 리뷰 수정 |
| DELETE | `/reviews/{id}` | 리뷰 삭제 |

#### 스케줄 (Schedules)
| Method | Endpoint | 설명 |
|--------|----------|------|
| GET | `/schedules/user/{userId}` | 사용자 스케줄 |
| GET | `/schedules/user/{userId}/date/{date}` | 날짜별 스케줄 |
| POST | `/schedules` | 스케줄 등록 |
| PUT | `/schedules/{id}` | 스케줄 수정 |
| PUT | `/schedules/{id}/complete` | 완료 토글 |
| DELETE | `/schedules/{id}` | 스케줄 삭제 |

#### 장소 (Places)
| Method | Endpoint | 설명 |
|--------|----------|------|
| GET | `/places/naver/search?query=` | 네이버 장소 검색 |
| GET | `/places/search?keyword=` | DB 장소 검색 |

#### 커뮤니티 (Posts & Comments)
| Method | Endpoint | 설명 |
|--------|----------|------|
| GET | `/posts` | 게시글 목록 |
| GET | `/posts/{id}` | 게시글 상세 |
| POST | `/posts` | 게시글 작성 |
| PUT | `/posts/{id}` | 게시글 수정 |
| DELETE | `/posts/{id}` | 게시글 삭제 |
| GET | `/comments/post/{postId}` | 댓글 목록 |
| POST | `/comments` | 댓글 작성 |
| DELETE | `/comments/{id}` | 댓글 삭제 |

#### AI 챗봇 (ChatBot)
| Method | Endpoint | 설명 |
|--------|----------|------|
| POST | `/chatbot/chat` | 챗봇 메시지 전송 |
| GET | `/chatbot/health` | 서비스 상태 확인 |

**챗봇 요청 형식:**
```json
{
  "message": "내일 수영 60분 추가해줘",
  "userId": "1",
  "context": "schedule"
}
```

**챗봇 응답 형식:**
```json
{
  "response": "내일 수영 60분 스케줄을 추가했습니다!",
  "action": "SCHEDULE_ADDED",
  "actionData": {
    "date": "2025-12-26",
    "exercise": "수영",
    "duration": 60
  }
}
```

---

## 🗄 데이터베이스 스키마

### ERD 요약

```
┌──────────────┐       ┌──────────────┐       ┌──────────────┐
│    users     │       │    videos    │       │   reviews    │
├──────────────┤       ├──────────────┤       ├──────────────┤
│ id (PK)      │◄──┐   │ id (PK)      │◄──┐   │ id (PK)      │
│ username     │   │   │ youtube_id   │   │   │ video_id (FK)│──►
│ password     │   │   │ title        │   │   │ user_id (FK) │──►
│ email        │   │   │ description  │   │   │ rating       │
│ nickname     │   │   │ channel_name │   │   │ content      │
│ height       │   │   │ thumbnail    │   │   │ created_at   │
│ weight       │   │   │ part         │   │   └──────────────┘
│ age          │   │   │ duration     │   │
│ gender       │   │   │ view_count   │   │   ┌──────────────┐
│ role         │   │   │ like_count   │   │   │  schedules   │
│ created_at   │   │   │ user_id (FK) │   │   ├──────────────┤
└──────────────┘   │   │ created_at   │   │   │ id (PK)      │
        ▲          │   └──────────────┘   │   │ user_id (FK) │──►
        │          │          ▲           │   │ date         │
        │          │          │           │   │ exercise     │
        │          │   ┌──────┴───────┐   │   │ body_part    │
        │          │   │  wishlists   │   │   │ duration     │
        │          │   ├──────────────┤   │   │ completed    │
        │          └───│ user_id (FK) │   │   │ created_at   │
        │              │ video_id (FK)│───┘   └──────────────┘
        │              │ created_at   │
        │              └──────────────┘       ┌──────────────┐
        │                                      │    posts     │
        │          ┌──────────────┐            ├──────────────┤
        │          │    places    │            │ id (PK)      │
        │          ├──────────────┤            │ user_id (FK) │──►
        │          │ id (PK)      │            │ title        │
        │          │ name         │            │ content      │
        │          │ category     │            │ created_at   │
        │          │ latitude     │            └──────────────┘
        │          │ longitude    │                   ▲
        │          │ address      │                   │
        │          │ phone        │            ┌──────┴───────┐
        │          │ created_at   │            │   comments   │
        │          └──────────────┘            ├──────────────┤
        │                                      │ id (PK)      │
        └──────────────────────────────────────│ user_id (FK) │
                                               │ post_id (FK) │
                                               │ content      │
                                               │ created_at   │
                                               └──────────────┘
```

### 테이블 상세

| 테이블 | 설명 | 주요 컬럼 |
|--------|------|----------|
| `users` | 회원 정보 | username, email, height, weight, role |
| `videos` | 운동 영상 | youtube_id, title, part, view_count |
| `reviews` | 영상 리뷰 | video_id, user_id, rating, content |
| `schedules` | 운동 일정 | user_id, date, exercise, body_part, completed |
| `wishlists` | 찜한 영상 | user_id, video_id |
| `places` | 운동 시설 | name, category, latitude, longitude |
| `posts` | 커뮤니티 게시글 | user_id, title, content |
| `comments` | 댓글 | user_id, post_id, content |

---

## 🔑 외부 API 설정

### 1. 네이버 클라우드 플랫폼 MAPS API

**용도:** 지도 표시, Reverse Geocoding (좌표 → 주소 변환)

**설정 방법:**
1. [네이버 클라우드 플랫폼](https://console.naver.com) 접속
2. **AI·NAVER API** → **NAVER Maps** 선택
3. Application 생성 후 **Application Key** 발급
4. 다음 API 활성화:
   - ✅ Dynamic Map
   - ✅ Reverse Geocoding
5. Web 서비스 URL 등록: `http://localhost:5173`, `http://localhost:8080`

**설정 위치:**
- 프론트엔드: `Map.vue`의 `ncpKeyId` 값
- 백엔드: `application.properties`의 `naver.maps.client.id`

---

### 2. 네이버 개발자 센터 검색 API

**용도:** 지역 검색 (운동 시설 검색)

**설정 방법:**
1. [네이버 개발자 센터](https://developers.naver.com) 접속
2. **애플리케이션 등록** → **검색 API** 선택
3. **Client ID**와 **Client Secret** 발급
4. 웹 서비스 URL 등록: `http://localhost:8080`

**설정 위치:**
```properties
# application.properties
naver.search.client.id=YOUR_CLIENT_ID
naver.search.client.secret=YOUR_CLIENT_SECRET
```

---

### 3. YouTube Data API v3

**용도:** 운동 영상 검색

**설정 방법:**
1. [Google Cloud Console](https://console.cloud.google.com) 접속
2. 프로젝트 생성 → **YouTube Data API v3** 활성화
3. **API 키** 발급

**설정 위치:**
```properties
# application.properties
youtube.api.key=YOUR_API_KEY
```

---

### 4. OpenAI GPT API (SSAFY GMS 게이트웨이)

**용도:** AI 챗봇, 종합 분석 리포트

**설정 위치:**
```java
// ChatGptService.java
private static final String GMS_KEY = "YOUR_GMS_KEY";
private static final String API_URL = "https://gms.ssafy.io/gmsapi/api.openai.com/v1/chat/completions";
```

---

## 🖼 화면 구성

### 1. 메인 페이지 (`/`)
- 서비스 소개 및 주요 기능 안내
- 인기 운동 영상 미리보기
- 빠른 메뉴 접근

### 2. 영상 목록 (`/videos`)
- 운동 영상 그리드 뷰
- 부위별 필터링 (전신, 상체, 하체, 복부)
- 검색 기능

### 3. 영상 상세 (`/videos/:id`)
- YouTube 영상 임베드 재생
- 리뷰 목록 및 작성
- 찜하기 기능

### 4. 운동 스케줄 (`/schedule`)
- 월간 캘린더 뷰
- 일정 등록/수정/삭제
- 완료 체크

### 5. 운동 통계 (`/workout-stats`)
- 신체 부위별 운동 부하 히트맵
- 운동별 점유율 파이 차트
- AI 종합 분석 리포트 (신체 밸런스 레이더 차트)

### 6. 운동 시설 지도 (`/map`)
- 네이버 지도 기반 시설 검색
- 현재 위치 기반 검색
- 마커 클릭 시 상세 정보

### 7. 커뮤니티 (`/community`)
- 게시글 목록
- 게시글 작성/수정/삭제
- 댓글 기능

### 8. AI 챗봇 (플로팅 버튼)
- 화면 우하단 🤖 아이콘
- 실시간 대화형 인터페이스
- 자연어 명령 처리

---

## 📄 라이선스

이 프로젝트는 MIT 라이선스를 따릅니다.

---

## 👥 개발 팀

<table>
  <tr>
    <td align="center">
      <a href="https://github.com/heojh922">
        <img src="https://github.com/heojh922.png" width="120px;" alt="허진혁"/><br />
        <sub><b>허진혁</b></sub>
      </a><br />
      <a href="https://github.com/heojh922">@heojh922</a><br />
      <a href="mailto:heojh922@gmail.com">heojh922@gmail.com</a>
    </td>
    <td align="center">
      <a href="https://github.com/jeongunun">
        <img src="https://github.com/jeongunun.png" width="120px;" alt="석정운"/><br />
        <sub><b>석정운</b></sub>
      </a><br />
      <a href="https://github.com/jeongunun">@jeongunun</a><br />
      <a href="mailto:sjwa0927@naver.com">sjwa0927@naver.com</a>
    </td>
  </tr>
</table>

---

**© 2025 SSAFIT Team. All Rights Reserved.**
