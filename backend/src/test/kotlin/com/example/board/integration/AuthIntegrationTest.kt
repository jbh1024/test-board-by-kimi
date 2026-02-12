package com.example.board.integration

import com.example.board.dto.LoginRequest
import com.example.board.dto.RegisterRequest
import com.example.board.entity.Role
import com.example.board.entity.User
import com.example.board.repository.UserRepository
import com.example.board.security.JwtUtil
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.test.mock.mockito.MockBean
import org.springframework.boot.test.web.client.TestRestTemplate
import org.springframework.http.HttpStatus
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.test.context.ActiveProfiles
import org.mockito.kotlin.any
import org.mockito.kotlin.whenever

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
@DisplayName("인증 통합 테스트")
class AuthIntegrationTest {

    @Autowired
    private lateinit var restTemplate: TestRestTemplate

    @Autowired
    private lateinit var userRepository: UserRepository

    @Autowired
    private lateinit var passwordEncoder: PasswordEncoder

    @MockBean
    private lateinit var jwtUtil: JwtUtil

    @BeforeEach
    fun setUp() {
        userRepository.deleteAll()
    }

    @Test
    @DisplayName("회원가입 → 로그인 → 내 정보 조회 통합 테스트")
    fun `complete auth flow should work`() {
        // Mock JWT 토큰 생성
        whenever(jwtUtil.generateAccessToken(any(), any(), any())).thenReturn("mock-access-token")
        whenever(jwtUtil.generateRefreshToken(any(), any(), any())).thenReturn("mock-refresh-token")

        // 1. 회원가입
        val registerRequest = RegisterRequest(
            email = "test@example.com",
            password = "password123",
            username = "TestUser"
        )

        val registerResponse = restTemplate.postForEntity(
            "/api/auth/register",
            registerRequest,
            Map::class.java
        )

        assertThat(registerResponse.statusCode).isEqualTo(HttpStatus.OK)
        assertThat(registerResponse.body?.get("accessToken")).isNotNull
        assertThat(registerResponse.body?.get("refreshToken")).isNotNull

        @Suppress("UNCHECKED_CAST")
        val user = registerResponse.body?.get("user") as Map<String, Any>
        assertThat(user["email"]).isEqualTo("test@example.com")
        assertThat(user["role"]).isEqualTo("USER")

        // 2. 로그인
        val loginRequest = LoginRequest(
            email = "test@example.com",
            password = "password123"
        )

        val loginResponse = restTemplate.postForEntity(
            "/api/auth/login",
            loginRequest,
            Map::class.java
        )

        assertThat(loginResponse.statusCode).isEqualTo(HttpStatus.OK)
        assertThat(loginResponse.body?.get("accessToken")).isNotNull

        // 3. 데이터베이스 확인
        val savedUser = userRepository.findByEmail("test@example.com")
        assertThat(savedUser).isPresent
        assertThat(savedUser.get().role).isEqualTo(Role.USER)
        assertThat(passwordEncoder.matches("password123", savedUser.get().password)).isTrue
    }

    @Test
    @DisplayName("중복 이메일 회원가입 실패 테스트")
    fun `register with duplicate email should fail`() {
        // given - 먼저 사용자 생성
        val existingUser = User(
            email = "existing@example.com",
            password = passwordEncoder.encode("password"),
            username = "Existing",
            role = Role.USER
        )
        userRepository.save(existingUser)

        // when - 같은 이메일로 회원가입 시도
        val request = RegisterRequest(
            email = "existing@example.com",
            password = "password123",
            username = "NewUser"
        )

        val response = restTemplate.postForEntity(
            "/api/auth/register",
            request,
            Map::class.java
        )

        // then
        assertThat(response.statusCode).isEqualTo(HttpStatus.CONFLICT)
    }

    @Test
    @DisplayName("잘못된 비밀번호로 로그인 실패 테스트")
    fun `login with wrong password should fail`() {
        // given - 사용자 생성
        val user = User(
            email = "user@example.com",
            password = passwordEncoder.encode("correctpassword"),
            username = "User",
            role = Role.USER
        )
        userRepository.save(user)

        // when - 잘못된 비밀번호로 로그인
        val request = LoginRequest(
            email = "user@example.com",
            password = "wrongpassword"
        )

        val response = restTemplate.postForEntity(
            "/api/auth/login",
            request,
            Map::class.java
        )

        // then
        assertThat(response.statusCode).isEqualTo(HttpStatus.UNAUTHORIZED)
    }

    @Test
    @DisplayName("유효하지 않은 이메일 형식 회원가입 실패 테스트")
    fun `register with invalid email should fail`() {
        // given
        val request = RegisterRequest(
            email = "invalid-email",
            password = "password123",
            username = "TestUser"
        )

        // when
        val response = restTemplate.postForEntity(
            "/api/auth/register",
            request,
            Map::class.java
        )

        // then
        assertThat(response.statusCode).isEqualTo(HttpStatus.BAD_REQUEST)
    }

    @Test
    @DisplayName("짧은 비밀번호 회원가입 실패 테스트")
    fun `register with short password should fail`() {
        // given
        val request = RegisterRequest(
            email = "test@example.com",
            password = "12345", // 6자 미만
            username = "TestUser"
        )

        // when
        val response = restTemplate.postForEntity(
            "/api/auth/register",
            request,
            Map::class.java
        )

        // then
        assertThat(response.statusCode).isEqualTo(HttpStatus.BAD_REQUEST)
    }
}
