package com.example.board.service

import com.example.board.dto.LoginRequest
import com.example.board.dto.RegisterRequest
import com.example.board.entity.Role
import com.example.board.entity.User
import com.example.board.exception.ConflictException
import com.example.board.exception.UnauthorizedException
import com.example.board.repository.UserRepository
import com.example.board.security.JwtUtil
import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.InjectMocks
import org.mockito.Mock
import org.mockito.junit.jupiter.MockitoExtension
import org.mockito.kotlin.any
import org.mockito.kotlin.never
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever
import org.springframework.security.authentication.AuthenticationManager
import org.springframework.security.authentication.BadCredentialsException
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
import org.springframework.security.crypto.password.PasswordEncoder
import java.util.Optional

@ExtendWith(MockitoExtension::class)
@DisplayName("AuthService 단위 테스트")
class AuthServiceTest {

    @Mock
    private lateinit var userRepository: UserRepository

    @Mock
    private lateinit var passwordEncoder: PasswordEncoder

    @Mock
    private lateinit var jwtUtil: JwtUtil

    @Mock
    private lateinit var authenticationManager: AuthenticationManager

    @InjectMocks
    private lateinit var authService: AuthService

    private lateinit var testUser: User

    @BeforeEach
    fun setUp() {
        testUser = User(
            id = 1L,
            email = "test@example.com",
            password = "encodedPassword",
            username = "TestUser",
            role = Role.USER
        )
    }

    @Test
    @DisplayName("회원가입 성공 테스트")
    fun `register should create new user with USER role`() {
        // given
        val request = RegisterRequest(
            email = "new@example.com",
            password = "password123",
            username = "NewUser"
        )
        
        val savedUser = User(
            id = 2L,
            email = request.email,
            password = "encodedPassword",
            username = request.username,
            role = Role.USER
        )

        whenever(userRepository.existsByEmail(request.email)).thenReturn(false)
        whenever(passwordEncoder.encode(request.password)).thenReturn("encodedPassword")
        whenever(userRepository.save(any<User>())).thenReturn(savedUser)
        whenever(jwtUtil.generateAccessToken(any(), any(), any())).thenReturn("accessToken")
        whenever(jwtUtil.generateRefreshToken(any(), any(), any())).thenReturn("refreshToken")

        // when
        val response = authService.register(request)

        // then
        assertThat(response.user.email).isEqualTo(request.email)
        assertThat(response.user.username).isEqualTo(request.username)
        assertThat(response.user.role).isEqualTo(Role.USER)
        assertThat(response.accessToken).isEqualTo("accessToken")
        assertThat(response.refreshToken).isEqualTo("refreshToken")

        verify(userRepository).existsByEmail(request.email)
        verify(passwordEncoder).encode(request.password)
        verify(userRepository).save(any<User>())
    }

    @Test
    @DisplayName("중복 이메일 회원가입 실패 테스트")
    fun `register should throw ConflictException when email exists`() {
        // given
        val request = RegisterRequest(
            email = "existing@example.com",
            password = "password123",
            username = "NewUser"
        )

        whenever(userRepository.existsByEmail(request.email)).thenReturn(true)

        // when & then
        assertThatThrownBy { authService.register(request) }
            .isInstanceOf(ConflictException::class.java)
            .hasMessageContaining("Email already registered")

        verify(userRepository).existsByEmail(request.email)
        verify(userRepository, never()).save(any())
    }

    @Test
    @DisplayName("로그인 성공 테스트")
    fun `login should return tokens when credentials valid`() {
        // given
        val request = LoginRequest(email = "test@example.com", password = "password123")

        whenever(authenticationManager.authenticate(any<UsernamePasswordAuthenticationToken>())).thenReturn(org.mockito.kotlin.mock())
        whenever(userRepository.findByEmail(request.email)).thenReturn(Optional.of(testUser))
        whenever(jwtUtil.generateAccessToken(any(), any(), any())).thenReturn("accessToken")
        whenever(jwtUtil.generateRefreshToken(any(), any(), any())).thenReturn("refreshToken")

        // when
        val response = authService.login(request)

        // then
        assertThat(response.user.email).isEqualTo(request.email)
        assertThat(response.accessToken).isEqualTo("accessToken")
        assertThat(response.refreshToken).isEqualTo("refreshToken")
    }

    @Test
    @DisplayName("잘못된 인증 정보로 로그인 실패 테스트")
    fun `login should throw UnauthorizedException when credentials invalid`() {
        // given
        val request = LoginRequest(email = "test@example.com", password = "wrongpassword")

        whenever(authenticationManager.authenticate(any<UsernamePasswordAuthenticationToken>())).thenThrow(BadCredentialsException("Bad credentials"))

        // when & then
        assertThatThrownBy { authService.login(request) }
            .isInstanceOf(UnauthorizedException::class.java)
            .hasMessageContaining("Invalid email or password")
    }

    @Test
    @DisplayName("토큰 갱신 성공 테스트")
    fun `refreshToken should return new access token`() {
        // given
        val refreshToken = "validRefreshToken"

        whenever(jwtUtil.validateToken(refreshToken)).thenReturn(true)
        whenever(jwtUtil.isRefreshToken(refreshToken)).thenReturn(true)
        whenever(jwtUtil.getUserIdFromToken(refreshToken)).thenReturn(1L)
        whenever(jwtUtil.getEmailFromToken(refreshToken)).thenReturn("test@example.com")
        whenever(jwtUtil.getRoleFromToken(refreshToken)).thenReturn("USER")
        whenever(userRepository.existsById(1L)).thenReturn(true)
        whenever(jwtUtil.generateAccessToken(1L, "test@example.com", "USER")).thenReturn("newAccessToken")

        // when
        val response = authService.refreshToken(com.example.board.dto.RefreshTokenRequest(refreshToken))

        // then
        assertThat(response.accessToken).isEqualTo("newAccessToken")
    }

    @Test
    @DisplayName("유효하지 않은 리프레시 토큰 갱신 실패 테스트")
    fun `refreshToken should throw UnauthorizedException when token invalid`() {
        // given
        val invalidToken = "invalidToken"

        whenever(jwtUtil.validateToken(invalidToken)).thenReturn(false)

        // when & then
        assertThatThrownBy { 
            authService.refreshToken(com.example.board.dto.RefreshTokenRequest(invalidToken)) 
        }
            .isInstanceOf(UnauthorizedException::class.java)
            .hasMessageContaining("Invalid refresh token")
    }

    @Test
    @DisplayName("현재 사용자 정보 조회 테스트")
    fun `getCurrentUser should return user info`() {
        // given
        whenever(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(testUser))

        // when
        val userDto = authService.getCurrentUser("test@example.com")

        // then
        assertThat(userDto.email).isEqualTo("test@example.com")
        assertThat(userDto.username).isEqualTo("TestUser")
    }
}
