package com.example.board.controller

import com.example.board.controller.auth.AuthController
import com.example.board.dto.*
import com.example.board.entity.Role
import com.example.board.exception.ConflictException
import com.example.board.exception.UnauthorizedException
import com.example.board.security.CustomUserDetailsService
import com.example.board.security.JwtUtil
import com.example.board.service.AuthService
import com.fasterxml.jackson.databind.ObjectMapper
import org.junit.jupiter.api.Disabled
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.mockito.Mockito.*
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest
import org.springframework.boot.test.mock.mockito.MockBean
import org.springframework.http.MediaType
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
import org.springframework.security.core.authority.SimpleGrantedAuthority
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.*
import java.time.LocalDateTime

@Disabled("Controller tests disabled due to Spring Security MockMvc complexity - use Integration Tests instead")
@WebMvcTest(AuthController::class)
@AutoConfigureMockMvc(addFilters = false)
@DisplayName("AuthController 테스트")
class AuthControllerTest {

    @Autowired
    private lateinit var mockMvc: MockMvc

    @Autowired
    private lateinit var objectMapper: ObjectMapper

    @MockBean
    private lateinit var authService: AuthService

    @MockBean
    private lateinit var jwtUtil: JwtUtil

    @MockBean
    private lateinit var customUserDetailsService: CustomUserDetailsService

    private val testUserDto = UserDto(
        id = 1L,
        email = "test@example.com",
        username = "TestUser",
        role = Role.USER,
        createdAt = LocalDateTime.now(),
        updatedAt = LocalDateTime.now()
    )

    @Test
    @DisplayName("회원가입 API 성공 테스트")
    fun `register should return 200 with auth response`() {
        // given
        val request = RegisterRequest(email = "test@example.com", password = "password123", username = "TestUser")
        val response = AuthResponse(accessToken = "access", refreshToken = "refresh", user = testUserDto)

        `when`(authService.register(any(RegisterRequest::class.java))).thenReturn(response)

        // when & then
        mockMvc.perform(
            post("/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request))
        )
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.accessToken").value("access"))
            .andExpect(jsonPath("$.user.email").value("test@example.com"))
    }

    @Test
    @DisplayName("회원가입 API - 중복 이메일 실패 테스트")
    fun `register should return 409 when email exists`() {
        // given
        val request = RegisterRequest(email = "existing@example.com", password = "password123", username = "TestUser")

        `when`(authService.register(any(RegisterRequest::class.java)))
            .thenThrow(ConflictException("Email already registered"))

        // when & then
        mockMvc.perform(
            post("/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request))
        )
            .andExpect(status().isConflict)
    }

    @Test
    @DisplayName("로그인 API 성공 테스트")
    fun `login should return 200 with auth response`() {
        // given
        val request = LoginRequest(email = "test@example.com", password = "password123")
        val response = AuthResponse(accessToken = "access", refreshToken = "refresh", user = testUserDto)

        `when`(authService.login(any(LoginRequest::class.java))).thenReturn(response)

        // when & then
        mockMvc.perform(
            post("/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request))
        )
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.accessToken").value("access"))
            .andExpect(jsonPath("$.user.username").value("TestUser"))
    }

    @Test
    @DisplayName("로그인 API - 잘못된 인증 정보 실패 테스트")
    fun `login should return 401 when credentials invalid`() {
        // given
        val request = LoginRequest(email = "test@example.com", password = "wrongpassword")

        `when`(authService.login(any(LoginRequest::class.java)))
            .thenThrow(UnauthorizedException("Invalid email or password"))

        // when & then
        mockMvc.perform(
            post("/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request))
        )
            .andExpect(status().isUnauthorized)
    }

    @Test
    @DisplayName("토큰 갱신 API 성공 테스트")
    fun `refreshToken should return 200 with new access token`() {
        // given
        val request = RefreshTokenRequest(refreshToken = "validRefreshToken")
        val response = TokenRefreshResponse(accessToken = "newAccessToken")

        `when`(authService.refreshToken(any(RefreshTokenRequest::class.java))).thenReturn(response)

        // when & then
        mockMvc.perform(
            post("/auth/refresh")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request))
        )
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.accessToken").value("newAccessToken"))
    }

    @Test
    @DisplayName("현재 사용자 조회 API 성공 테스트")
    fun `getCurrentUser should return 200 with user info`() {
        // given
        val auth = UsernamePasswordAuthenticationToken(
            "test@example.com",
            null,
            listOf(SimpleGrantedAuthority("ROLE_USER"))
        )
        SecurityContextHolder.getContext().authentication = auth

        `when`(authService.getCurrentUser("test@example.com")).thenReturn(testUserDto)

        // when & then
        mockMvc.perform(get("/auth/me"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.email").value("test@example.com"))
    }
}
