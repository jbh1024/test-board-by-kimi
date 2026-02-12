package com.example.board.service

import com.example.board.dto.*
import com.example.board.entity.Role
import com.example.board.entity.User
import com.example.board.exception.BadRequestException
import com.example.board.exception.ResourceNotFoundException
import com.example.board.repository.CommentRepository
import com.example.board.repository.PostRepository
import com.example.board.repository.UserRepository
import org.springframework.data.domain.PageRequest
import org.springframework.data.domain.Sort
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.time.temporal.TemporalAdjusters

@Service
class AdminService(
    private val userRepository: UserRepository,
    private val postRepository: PostRepository,
    private val commentRepository: CommentRepository,
    private val categoryService: CategoryService
) {

    // User Management
    @Transactional(readOnly = true)
    fun getAllUsers(): List<UserListDto> {
        return userRepository.findAll(Sort.by("createdAt").descending()).map { user ->
            UserListDto(
                id = user.id,
                email = user.email,
                username = user.username,
                role = user.role,
                postCount = postRepository.countByAuthorId(user.id),
                commentCount = commentRepository.countByAuthorId(user.id),
                createdAt = user.createdAt
            )
        }
    }

    @Transactional
    fun updateUserRole(userId: Long, newRole: Role, currentUser: User): UserListDto {
        // Prevent self-demotion from ADMIN
        if (userId == currentUser.id && newRole != Role.ADMIN) {
            throw BadRequestException("Cannot change your own ADMIN role")
        }

        val user = userRepository.findById(userId)
            .orElseThrow { ResourceNotFoundException("User not found with id: $userId") }

        // Update role
        val updatedUser = user.copy(role = newRole)
        val savedUser = userRepository.save(updatedUser)

        return UserListDto(
            id = savedUser.id,
            email = savedUser.email,
            username = savedUser.username,
            role = savedUser.role,
            postCount = postRepository.countByAuthorId(savedUser.id),
            commentCount = commentRepository.countByAuthorId(savedUser.id),
            createdAt = savedUser.createdAt
        )
    }

    @Transactional
    fun deleteUser(userId: Long, currentUser: User) {
        // Prevent self-deletion
        if (userId == currentUser.id) {
            throw BadRequestException("Cannot delete your own account")
        }

        if (!userRepository.existsById(userId)) {
            throw ResourceNotFoundException("User not found with id: $userId")
        }

        userRepository.deleteById(userId)
    }

    // Statistics
    @Transactional(readOnly = true)
    fun getDashboardStatistics(): DashboardStatistics {
        val totalUsers = userRepository.count()
        val totalPosts = postRepository.count()
        val totalComments = commentRepository.count()
        val totalAttachments = 0L // Will be implemented with attachment repository

        // Today's stats
        val today = LocalDate.now().atStartOfDay()
        val todayPosts = postRepository.countByCreatedAtAfter(today)
        val todayComments = commentRepository.countByCreatedAtAfter(today)

        // Posts by category
        val categories = categoryService.getAllCategories()
        val postsByCategory = categories.map { category ->
            CategoryStat(
                categoryName = category.name,
                count = category.postCount
            )
        }.sortedByDescending { it.count }

        // Posts by month (last 6 months)
        val postsByMonth = getPostsByMonth()

        // Recent posts (last 5)
        val recentPostsPage = postRepository.findAllWithAuthorAndCategory(
            PageRequest.of(0, 5, Sort.by("createdAt").descending())
        )
        val recentPosts = recentPostsPage.content.map { post ->
            val commentCount = commentRepository.countByPostId(post.id)
            PostSummaryDto.fromEntity(post, commentCount)
        }

        // Recent users (last 5)
        val recentUsers = userRepository.findAll(
            PageRequest.of(0, 5, Sort.by("createdAt").descending())
        ).content.map { user ->
            UserListDto(
                id = user.id,
                email = user.email,
                username = user.username,
                role = user.role,
                postCount = postRepository.countByAuthorId(user.id),
                commentCount = commentRepository.countByAuthorId(user.id),
                createdAt = user.createdAt
            )
        }

        return DashboardStatistics(
            totalUsers = totalUsers,
            totalPosts = totalPosts,
            totalComments = totalComments,
            totalAttachments = totalAttachments,
            todayPosts = todayPosts,
            todayComments = todayComments,
            postsByCategory = postsByCategory,
            postsByMonth = postsByMonth,
            recentPosts = recentPosts,
            recentUsers = recentUsers
        )
    }

    private fun getPostsByMonth(): List<MonthlyStat> {
        val result = mutableListOf<MonthlyStat>()
        val formatter = DateTimeFormatter.ofPattern("yyyy-MM")
        
        for (i in 5 downTo 0) {
            val monthDate = LocalDate.now().minusMonths(i.toLong())
            val monthStart = monthDate.withDayOfMonth(1).atStartOfDay()
            val monthEnd = monthDate.with(TemporalAdjusters.lastDayOfMonth()).atTime(23, 59, 59)
            
            val count = postRepository.countByCreatedAtBetween(monthStart, monthEnd)
            result.add(MonthlyStat(
                month = monthDate.format(formatter),
                count = count
            ))
        }
        
        return result
    }
}
