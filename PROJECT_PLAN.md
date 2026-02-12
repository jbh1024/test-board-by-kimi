# 📋 게시판 프로젝트 계획서

## 1. 프로젝트 개요

### 기술 스택
| 구분 | 기술 |
|------|------|
| Frontend | React 18+, TypeScript, React Router, Axios, Tailwind CSS |
| Backend | Spring Boot 3.x, Kotlin, JPA/Hibernate |
| Database | H2 (local), MySQL (production) |
| 인증 | JWT (JSON Web Token) |
| 빌드 도구 | Gradle (Kotlin DSL) |

---

## 2. 프로젝트 구조

```
test-board-by-kimi/
├── frontend/                    # React 프론트엔드
│   ├── public/
│   ├── src/
│   │   ├── api/                # API 클라이언트
│   │   ├── components/         # 공통 컴포넌트
│   │   │   ├── common/         # Button, Input, Modal 등
│   │   │   ├── layout/         # Header, Footer, Sidebar
│   │   │   └── board/          # 게시판 관련 컴포넌트
│   │   ├── pages/              # 페이지 컴포넌트
│   │   │   ├── auth/           # Login, Register
│   │   │   ├── board/          # 게시글 목록, 상세, 작성/수정
│   │   │   └── admin/          # 관리자 페이지
│   │   ├── hooks/              # Custom Hooks
│   │   ├── store/              # 상태 관리 (Context API or Zustand)
│   │   ├── types/              # TypeScript 타입 정의
│   │   ├── utils/              # 유틸리티 함수
│   │   └── App.tsx
│   ├── package.json
│   └── vite.config.ts
│
├── backend/                     # Spring Boot 백엔드
│   ├── src/main/kotlin/com/example/board/
│   │   ├── config/             # 설정 클래스 (Security, JWT, Web)
│   │   ├── controller/         # REST API 컨트롤러
│   │   │   ├── auth/
│   │   │   ├── board/
│   │   │   ├── admin/
│   │   │   └── file/
│   │   ├── service/            # 비즈니스 로직
│   │   ├── repository/         # 데이터 접근 계층
│   │   ├── entity/             # JPA 엔티티
│   │   ├── dto/                # 데이터 전송 객체
│   │   ├── security/           # JWT, 인증/인가
│   │   ├── exception/          # 예외 처리
│   │   └── util/               # 유틸리티
│   ├── src/main/resources/
│   │   ├── application.yml     # 공통 설정
│   │   ├── application-local.yml
│   │   ├── application-prod.yml
│   │   └── db/migration/       # Flyway 마이그레이션 (선택)
│   └── build.gradle.kts
│
├── uploads/                     # 파일 업로드 디렉토리
└── README.md
```

---

## 3. ERD (Entity Relationship Diagram)

```
┌─────────────┐       ┌─────────────┐       ┌─────────────┐
│    users    │       │   posts     │       │  categories │
├─────────────┤       ├─────────────┤       ├─────────────┤
│ id (PK)     │──┐    │ id (PK)     │   ┌───│ id (PK)     │
│ email       │  │    │ title       │   │   │ name        │
│ password    │  │    │ content     │   │   │ description │
│ username    │  │    │ user_id(FK) │───┘   │ created_at  │
│ role        │  │    │ category_id │───────│ updated_at  │
│ created_at  │  │    │ view_count  │       └─────────────┘
│ updated_at  │  │    │ created_at  │
└─────────────┘  │    │ updated_at  │
                 │    └─────────────┘
                 │           │
                 │    ┌──────┴──────┐
                 │    │  comments   │
                 │    ├─────────────┤
                 │    │ id (PK)     │
                 └───>│ user_id(FK) │
                      │ post_id(FK) │
                      │ content     │
                      │ created_at  │
                      └─────────────┘

┌─────────────┐
│ attachments │
├─────────────┤
│ id (PK)     │
│ post_id(FK) │
│ file_name   │
│ file_path   │
│ file_size   │
│ file_type   │
│ created_at  │
└─────────────┘
```

---

## 4. API 설계

### 인증 API
| Method | Endpoint | 설명 | 권한 |
|--------|----------|------|------|
| POST | /api/auth/register | 회원가입 | PUBLIC |
| POST | /api/auth/login | 로그인 | PUBLIC |
| POST | /api/auth/refresh | 토큰 갱신 | USER+ |

### 게시판 API
| Method | Endpoint | 설명 | 권한 |
|--------|----------|------|------|
| GET | /api/posts | 게시글 목록 (페이징, 검색, 필터) | PUBLIC |
| GET | /api/posts/{id} | 게시글 상세 | PUBLIC |
| POST | /api/posts | 게시글 작성 | USER+ |
| PUT | /api/posts/{id} | 게시글 수정 | 작성자/관리자/매니저 |
| DELETE | /api/posts/{id} | 게시글 삭제 | ADMIN only |
| GET | /api/categories | 카테고리 목록 | PUBLIC |

### 댓글 API
| Method | Endpoint | 설명 | 권한 |
|--------|----------|------|------|
| GET | /api/posts/{id}/comments | 댓글 목록 | PUBLIC |
| POST | /api/posts/{id}/comments | 댓글 작성 | USER+ |
| PUT | /api/comments/{id} | 댓글 수정 | 작성자/관리자/매니저 |
| DELETE | /api/comments/{id} | 댓글 삭제 | ADMIN only |

### 파일 API
| Method | Endpoint | 설명 | 권한 |
|--------|----------|------|------|
| POST | /api/files/upload | 파일 업로드 | USER+ |
| GET | /api/files/{id}/download | 파일 다운로드 | PUBLIC |
| DELETE | /api/files/{id} | 파일 삭제 | ADMIN only |

### 관리자 API
| Method | Endpoint | 설명 | 권한 |
|--------|----------|------|------|
| GET | /api/admin/users | 사용자 목록 | ADMIN, MANAGER |
| PUT | /api/admin/users/{id}/role | 권한 변경 | ADMIN only |
| DELETE | /api/admin/users/{id} | 사용자 삭제 | ADMIN only |
| GET | /api/admin/posts | 전체 게시글 관리 | ADMIN, MANAGER |
| GET | /api/admin/categories | 카테고리 관리 | ADMIN, MANAGER |
| POST | /api/admin/categories | 카테고리 생성 | ADMIN, MANAGER |
| PUT | /api/admin/categories/{id} | 카테고리 수정 | ADMIN, MANAGER |
| DELETE | /api/admin/categories/{id} | 카테고리 삭제 | ADMIN only |
| GET | /api/admin/statistics | 통계 데이터 | ADMIN, MANAGER |

---

## 5. 페이지 구성

### 사용자 페이지
| URL | 설명 | 접근 권한 |
|-----|------|----------|
| /login | 로그인 | PUBLIC |
| /register | 회원가입 | PUBLIC |
| / | 게시글 목록 | PUBLIC |
| /posts/:id | 게시글 상세 | PUBLIC |
| /posts/new | 게시글 작성 | USER+ |
| /posts/:id/edit | 게시글 수정 | 작성자/관리자/매니저 |

### 관리자 페이지
| URL | 설명 | 접근 권한 |
|-----|------|----------|
| /admin | 관리자 대시보드 | ADMIN, MANAGER |
| /admin/users | 사용자 관리 | ADMIN, MANAGER |
| /admin/posts | 게시글 관리 | ADMIN, MANAGER |
| /admin/categories | 카테고리 관리 | ADMIN, MANAGER |
| /admin/statistics | 통계 | ADMIN, MANAGER |

---

## 6. 작업 계획 (WBS)

### Phase 1: 프로젝트 초기 설정
- [ ] 1.1 백엔드 프로젝트 생성 (Spring Initializr)
- [ ] 1.2 프론트엔드 프로젝트 생성 (Vite + React + TypeScript)
- [ ] 1.3 데이터베이스 설정 (H2 local, MySQL prod)
- [ ] 1.4 공통 설정 (CORS, profiles)

### Phase 2: 인증 시스템
- [ ] 2.1 JWT 유틸리티 구현
- [ ] 2.2 Spring Security 설정
- [ ] 2.3 회원가입 API
- [ ] 2.4 로그인 API
- [ ] 2.5 프론트엔드 로그인/회원가입 페이지
- [ ] 2.6 인증 상태 관리 (Context/Zustand)

### Phase 3: 게시판 기본 기능
- [ ] 3.1 엔티티 설계 (User, Post, Category)
- [ ] 3.2 게시글 CRUD API
- [ ] 3.3 카테고리 API
- [ ] 3.4 게시글 목록 페이지
- [ ] 3.5 게시글 상세 페이지
- [ ] 3.6 게시글 작성/수정 페이지

### Phase 4: 부가 기능
- [ ] 4.1 댓글 엔티티 및 API
- [ ] 4.2 댓글 컴포넌트
- [ ] 4.3 파일 업로드 API
- [ ] 4.4 파일 다운로드 기능
- [ ] 4.5 첨부파일 UI

### Phase 5: 관리자 기능
- [ ] 5.1 관리자 레이아웃/사이드바
- [ ] 5.2 사용자 관리 API
- [ ] 5.3 사용자 관리 페이지
- [ ] 5.4 게시글 관리 페이지
- [ ] 5.5 카테고리 관리 페이지
- [ ] 5.6 통계 API 및 대시보드

### Phase 6: 마무리
- [ ] 6.1 권한별 접근 제어 테스트
- [ ] 6.2 API 문서화 (Swagger)
- [ ] 6.3 README 작성
- [ ] 6.4 배포 설정

---

## 7. 권한 매트릭스

| 기능 | ANONYMOUS | USER | MANAGER | ADMIN |
|------|:---------:|:----:|:-------:|:-----:|
| 게시글 조회 | ✅ | ✅ | ✅ | ✅ |
| 게시글 작성 | ❌ | ✅ | ✅ | ✅ |
| 게시글 수정 | ❌ | 본인 | 전체 | 전체 |
| 게시글 삭제 | ❌ | ❌ | ❌ | ✅ |
| 댓글 작성 | ❌ | ✅ | ✅ | ✅ |
| 댓글 삭제 | ❌ | ❌ | ❌ | ✅ |
| 관리자 페이지 접근 | ❌ | ❌ | ✅ | ✅ |
| 사용자 권한 변경 | ❌ | ❌ | ❌ | ✅ |
| 카테고리 관리 | ❌ | ❌ | ✅ | ✅ |
| 통계 조회 | ❌ | ❌ | ✅ | ✅ |

---

## 8. 환경별 설정

### Local (application-local.yml)
```yaml
spring:
  datasource:
    url: jdbc:h2:mem:boarddb
    driver-class-name: org.h2.Driver
  h2:
    console:
      enabled: true
  jpa:
    hibernate:
      ddl-auto: create-drop
```

### Production (application-prod.yml)
```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/boarddb
    driver-class-name: com.mysql.cj.jdbc.Driver
  jpa:
    hibernate:
      ddl-auto: validate
```

---

## 9. 참고사항

### JWT 구조
- Access Token: 30분 유효
- Refresh Token: 7일 유효
- Authorization 헤더: `Bearer <token>`

### 파일 업로드
- 최대 파일 크기: 10MB
- 저장 경로: `/uploads/{yyyy}/{mm}/{dd}/`
- 허용 확장자: 이미지(jpg, png, gif), 문서(pdf, doc, docx)

### 페이징
- 기본 페이지 크기: 10
- 정렬: 최신순 (createdAt DESC)
