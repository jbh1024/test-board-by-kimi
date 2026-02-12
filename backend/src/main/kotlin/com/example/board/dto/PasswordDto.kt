package com.example.board.dto

import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size

// 비밀번호 변경 요청
data class ChangePasswordRequest(
    @field:NotBlank(message = "Current password is required")
    val currentPassword: String,

    @field:NotBlank(message = "New password is required")
    @field:Size(min = 6, message = "Password must be at least 6 characters")
    val newPassword: String,

    @field:NotBlank(message = "Confirm password is required")
    val confirmPassword: String
)

// 관리자용 비밀번호 초기화 요청 (ADMIN만 가능)
data class ResetPasswordRequest(
    @field:NotBlank(message = "New password is required")
    @field:Size(min = 6, message = "Password must be at least 6 characters")
    val newPassword: String
)
