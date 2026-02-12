package com.example.board.service

import com.example.board.dto.*
import com.example.board.entity.Role
import com.example.board.entity.User
import com.example.board.exception.BadRequestException
import com.example.board.exception.ConflictException
import com.example.board.exception.UnauthorizedException
import com.example.board.repository.UserRepository
import com.example.board.security.JwtUtil
import org.springframework.security.authentication.AuthenticationManager
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class AuthService(
    private val userRepository: UserRepository,
    private val passwordEncoder: PasswordEncoder,
    private val jwtUtil: JwtUtil,
    private val authenticationManager: AuthenticationManager
) {

    @Transactional
    fun register(request: RegisterRequest): AuthResponse {
        // Check if email already exists
        if (userRepository.existsByEmail(request.email)) {
            throw ConflictException("Email already registered: ${request.email}")
        }

        // Create new user with USER role
        val user = User(
            email = request.email,
            password = passwordEncoder.encode(request.password),
            username = request.username,
            role = Role.USER
        )

        val savedUser = userRepository.save(user)

        // Generate tokens
        val accessToken = jwtUtil.generateAccessToken(
            savedUser.id,
            savedUser.email,
            savedUser.role.name
        )
        val refreshToken = jwtUtil.generateRefreshToken(
            savedUser.id,
            savedUser.email,
            savedUser.role.name
        )

        return AuthResponse(
            accessToken = accessToken,
            refreshToken = refreshToken,
            user = UserDto.fromEntity(savedUser)
        )
    }

    @Transactional(readOnly = true)
    fun login(request: LoginRequest): AuthResponse {
        try {
            authenticationManager.authenticate(
                UsernamePasswordAuthenticationToken(
                    request.email,
                    request.password
                )
            )
        } catch (e: Exception) {
            throw UnauthorizedException("Invalid email or password")
        }

        val user = userRepository.findByEmail(request.email)
            .orElseThrow { UnauthorizedException("User not found") }

        val accessToken = jwtUtil.generateAccessToken(
            user.id,
            user.email,
            user.role.name
        )
        val refreshToken = jwtUtil.generateRefreshToken(
            user.id,
            user.email,
            user.role.name
        )

        return AuthResponse(
            accessToken = accessToken,
            refreshToken = refreshToken,
            user = UserDto.fromEntity(user)
        )
    }

    @Transactional(readOnly = true)
    fun refreshToken(request: RefreshTokenRequest): TokenRefreshResponse {
        val refreshToken = request.refreshToken

        if (!jwtUtil.validateToken(refreshToken) || !jwtUtil.isRefreshToken(refreshToken)) {
            throw UnauthorizedException("Invalid refresh token")
        }

        val userId = jwtUtil.getUserIdFromToken(refreshToken)
            ?: throw UnauthorizedException("Invalid refresh token")
        
        val email = jwtUtil.getEmailFromToken(refreshToken)
            ?: throw UnauthorizedException("Invalid refresh token")
        
        val role = jwtUtil.getRoleFromToken(refreshToken)
            ?: throw UnauthorizedException("Invalid refresh token")

        // Verify user still exists
        if (!userRepository.existsById(userId)) {
            throw UnauthorizedException("User not found")
        }

        val newAccessToken = jwtUtil.generateAccessToken(userId, email, role)

        return TokenRefreshResponse(accessToken = newAccessToken)
    }

    @Transactional(readOnly = true)
    fun getCurrentUser(email: String): UserDto {
        val user = userRepository.findByEmail(email)
            .orElseThrow { UnauthorizedException("User not found") }
        return UserDto.fromEntity(user)

    }

    @Transactional
    fun changePassword(userId: Long, request: ChangePasswordRequest): UserDto {
        // Validate new password confirmation
        if (request.newPassword != request.confirmPassword) {
            throw BadRequestException("New password and confirm password do not match")
        }

        val user = userRepository.findById(userId)
            .orElseThrow { UnauthorizedException("User not found") }

        // Verify current password
        if (!passwordEncoder.matches(request.currentPassword, user.password)) {
            throw BadRequestException("Current password is incorrect")
        }

        // Update password
        user.password = passwordEncoder.encode(request.newPassword)
        val updatedUser = userRepository.save(user)

        return UserDto.fromEntity(updatedUser)
    }

    @Transactional
    fun resetPassword(userId: Long, newPassword: String, adminUser: User): UserDto {
        // Only ADMIN can reset passwords
        if (adminUser.role != Role.ADMIN) {
            throw UnauthorizedException("Only administrators can reset passwords")
        }

        val user = userRepository.findById(userId)
            .orElseThrow { UnauthorizedException("User not found") }

        // Prevent admin from resetting their own password through this endpoint
        if (user.id == adminUser.id) {
            throw BadRequestException("Use change password endpoint to change your own password")
        }

        // Update password
        user.password = passwordEncoder.encode(newPassword)
        val updatedUser = userRepository.save(user)

        return UserDto.fromEntity(updatedUser)
    }
}
