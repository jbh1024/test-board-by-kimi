package com.example.board.controller.auth

import com.example.board.dto.*
import com.example.board.entity.User
import com.example.board.service.AuthService
import jakarta.validation.Valid
import org.springframework.http.ResponseEntity
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.security.core.userdetails.UserDetails
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/auth")
class AuthController(
    private val authService: AuthService
) {

    @PostMapping("/register")
    fun register(@Valid @RequestBody request: RegisterRequest): ResponseEntity<AuthResponse> {
        val response = authService.register(request)
        return ResponseEntity.ok(response)
    }

    @PostMapping("/login")
    fun login(@Valid @RequestBody request: LoginRequest): ResponseEntity<AuthResponse> {
        val response = authService.login(request)
        return ResponseEntity.ok(response)
    }

    @PostMapping("/refresh")
    fun refreshToken(@Valid @RequestBody request: RefreshTokenRequest): ResponseEntity<TokenRefreshResponse> {
        val response = authService.refreshToken(request)
        return ResponseEntity.ok(response)
    }

    @GetMapping("/me")
    fun getCurrentUser(@AuthenticationPrincipal userDetails: UserDetails): ResponseEntity<UserDto> {
        val user = authService.getCurrentUser(userDetails.username)
        return ResponseEntity.ok(user)
    }

    @PutMapping("/password")
    @PreAuthorize("hasAnyRole('USER', 'MANAGER', 'ADMIN')")
    fun changePassword(
        @Valid @RequestBody request: ChangePasswordRequest,
        @AuthenticationPrincipal currentUser: User
    ): ResponseEntity<UserDto> {
        val user = authService.changePassword(currentUser.id, request)
        return ResponseEntity.ok(user)
    }

    @PutMapping("/password/reset/{userId}")
    @PreAuthorize("hasRole('ADMIN')")
    fun resetPassword(
        @PathVariable userId: Long,
        @Valid @RequestBody request: ResetPasswordRequest,
        @AuthenticationPrincipal adminUser: User
    ): ResponseEntity<UserDto> {
        val user = authService.resetPassword(userId, request.newPassword, adminUser)
        return ResponseEntity.ok(user)
    }
}
