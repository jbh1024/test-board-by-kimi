package com.example.board.dto

import com.example.board.entity.Role
import java.time.LocalDateTime

// User Management DTOs
data class UserListDto(
    val id: Long,
    val email: String,
    val username: String,
    val role: Role,
    val postCount: Long,
    val commentCount: Long,
    val createdAt: LocalDateTime
)

data class UpdateUserRoleRequest(
    val role: Role
)

// Statistics DTOs
data class DashboardStatistics(
    val totalUsers: Long,
    val totalPosts: Long,
    val totalComments: Long,
    val totalAttachments: Long,
    val todayPosts: Long,
    val todayComments: Long,
    val postsByCategory: List<CategoryStat>,
    val postsByMonth: List<MonthlyStat>,
    val recentPosts: List<PostSummaryDto>,
    val recentUsers: List<UserListDto>
)

data class CategoryStat(
    val categoryName: String,
    val count: Long
)

data class MonthlyStat(
    val month: String,
    val count: Long
)
