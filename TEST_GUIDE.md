# 테스트 가이드

## 📋 테스트 구조

```
backend/src/test/
├── kotlin/com/example/board/
│   ├── repository/           # Repository Layer Tests (@DataJpaTest)
│   │   ├── UserRepositoryTest.kt
│   │   ├── PostRepositoryTest.kt
│   │   └── CategoryRepositoryTest.kt
│   ├── service/              # Service Layer Tests (Mockito)
│   │   ├── AuthServiceTest.kt
│   │   └── PostServiceTest.kt
│   ├── controller/           # Controller Layer Tests (MockMvc)
│   │   ├── AuthControllerTest.kt
│   │   └── PostControllerTest.kt
│   └── integration/          # Integration Tests (@SpringBootTest)
│       ├── AuthIntegrationTest.kt
│       └── PostIntegrationTest.kt
└── resources/
    └── application-test.yml  # Test Configuration

frontend/src/
├── test/
│   └── setup.ts              # Test Setup & Mocks
└── store/__tests__/
    └── authStore.test.ts     # Zustand Store Tests
└── components/common/__tests__/
    └── ProtectedRoute.test.tsx # Component Tests
```

---

## 🚀 테스트 실행 방법

### 백엔드 테스트

```bash
cd backend

# 모든 테스트 실행
./gradlew test

# 특정 테스트 클래스 실행
./gradlew test --tests "com.example.board.repository.UserRepositoryTest"

# 통합 테스트만 실행
./gradlew test --tests "com.example.board.integration.*"

# 테스트 리포트 보기
open build/reports/tests/test/index.html
```

### 프론트엔드 테스트

```bash
cd frontend

# 테스트 실행 (watch 모드)
npm run test

# 테스트 한 번만 실행
npm run test -- --run

# 커버리지 보고서 생성
npm run test:coverage

# UI 모드로 테스트 실행
npm run test:ui
```

---

## 🧪 테스트 유형 설명

### 1. Repository 테스트 (@DataJpaTest)
- **목적**: 데이터베이스 쿼리 및 JPA 메서드 검증
- **DB**: H2 인메모리 데이터베이스
- **특징**: 실제 DB 사용, 트랜잭션 롤백
- **예시**: `UserRepositoryTest`

```kotlin
@DataJpaTest
@ActiveProfiles("test")
class UserRepositoryTest {
    // 테스트 코드
}
```

### 2. Service 테스트 (Mockito)
- **목적**: 비즈니스 로직 단위 테스트
- **특징**: 의존성 Mocking, 순수 자바 테스트
- **예시**: `AuthServiceTest`

```kotlin
@ExtendWith(MockitoExtension::class)
class AuthServiceTest {
    @Mock lateinit var userRepository: UserRepository
    @InjectMocks lateinit var authService: AuthService
    // 테스트 코드
}
```

### 3. Controller 테스트 (MockMvc)
- **목적**: HTTP 요청/응답 검증
- **특징**: 서블릿 컨테이너 없이 테스트
- **예시**: `AuthControllerTest`

```kotlin
@WebMvcTest(AuthController::class)
@AutoConfigureMockMvc(addFilters = false)
class AuthControllerTest {
    @Autowired lateinit var mockMvc: MockMvc
    // 테스트 코드
}
```

### 4. 통합 테스트 (@SpringBootTest)
- **목적**: 전체 애플리케이션 흐름 검증
- **특징**: 실제 HTTP 요청, 전체 스택 테스트
- **예시**: `AuthIntegrationTest`

```kotlin
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
class AuthIntegrationTest {
    @Autowired lateinit var restTemplate: TestRestTemplate
    // 테스트 코드
}
```

---

## 📊 테스트 커버리지

### 백엔드 커버리지 체크

```bash
./gradlew test jacocoTestReport
open build/jacocoHtml/index.html
```

### 주요 테스트 시나리오

| 기능 | 테스트 항목 |
|------|------------|
| **인증** | 회원가입, 로그인, 토큰 갱신, 권한 확인 |
| **게시글** | CRUD, 페이징, 검색, 카테고리 필터링 |
| **댓글** | 작성, 수정, 삭제, 권한 체크 |
| **파일** | 업로드, 다운로드, 삭제 |
| **관리자** | 통계, 사용자 관리, 카테고리 관리 |

---

## ✅ 테스트 작성 가이드

### 테스트 메서드 명명 규칙

```kotlin
@Test
@DisplayName("설명적인 한글 테스트명")
fun `한글로된_테스트_설명() {
    // given - 준비
    
    // when - 실행
    
    // then - 검증
}
```

### 테스트 데이터 관리

1. **@BeforeEach**: 각 테스트 전 데이터 초기화
2. **given/when/then**: 명확한 테스트 구조
3. **fixture**: 재사용 가능한 테스트 데이터

### Mock 사용 시 주의사항

- Mock 객체는 `verify()`로 호출 검증
- 불필요한 Mock은 만들지 않기
- `@MockBean` vs `@Mock` 구분해서 사용

---

## 🔧 문제 해결

### 테스트 실패 시 체크리스트

1. **application-test.yml 설정 확인**
   - H2 DB 설정
   - JWT secret 설정

2. **테스트 순서 의존성**
   - 각 테스트는 독립적으로 실행되어야 함
   - `@BeforeEach`로 데이터 정리

3. **시간 관련 테스트**
   - `LocalDateTime.now()` 사용 시 주의
   - 고정된 시간 사용 권장

4. **파일 업로드 테스트**
   - 테스트용 upload 디렉토리 사용
   - 테스트 후 정리

---

## 📝 CI/CD 통합

### GitHub Actions 예시

```yaml
name: Test

on: [push, pull_request]

jobs:
  backend-test:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v3
      - name: Set up JDK 17
        uses: actions/setup-java@v3
        with:
          java-version: '17'
          distribution: 'temurin'
      - name: Run Tests
        run: ./gradlew test
      
  frontend-test:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v3
      - name: Set up Node
        uses: actions/setup-node@v3
        with:
          node-version: '18'
      - name: Install dependencies
        run: cd frontend && npm ci
      - name: Run Tests
        run: cd frontend && npm run test -- --run
```

---

## 📚 참고 자료

- [JUnit 5 User Guide](https://junit.org/junit5/docs/current/user-guide/)
- [Mockito Documentation](https://javadoc.io/doc/org.mockito/mockito-core/latest/org/mockito/Mockito.html)
- [Spring Boot Testing](https://docs.spring.io/spring-boot/docs/current/reference/html/features.html#features.testing)
- [Vitest Documentation](https://vitest.dev/)
- [React Testing Library](https://testing-library.com/docs/react-testing-library/intro/)
