package com.example.board.dto

import com.example.board.entity.Category
import com.example.board.entity.Post
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Size
import java.time.LocalDateTime

// Request DTOs
data class PostCreateRequest(
    @field:NotBlank(message = "Title is required")
    @field:Size(min = 2, max = 200, message = "Title must be between 2 and 200 characters")
    val title: String,

    @field:NotBlank(message = "Content is required")
    val content: String,

    @field:NotNull(message = "Category is required")
    val categoryId: Long
)

data class PostUpdateRequest(
    @field:NotBlank(message = "Title is required")
    @field:Size(min = 2, max = 200, message = "Title must be between 2 and 200 characters")
    val title: String,

    @field:NotBlank(message = "Content is required")
    val content: String,

    @field:NotNull(message = "Category is required")
    val categoryId: Long
)

// Response DTOs
data class PostDto(
    val id: Long,
    val title: String,
    val content: String,
    val author: UserSummaryDto,
    val category: CategorySummaryDto,
    val viewCount: Int,
    val commentCount: Long,
    val attachments: List<AttachmentDto>,
    val createdAt: LocalDateTime,
    val updatedAt: LocalDateTime
) {
    companion object {
        fun fromEntity(post: Post, commentCount: Long = 0, attachments: List<AttachmentDto> = emptyList()): PostDto {
            return PostDto(
                id = post.id,
                title = post.title,
                content = post.content,
                author = UserSummaryDto.fromEntity(post.author),
                category = CategorySummaryDto.fromEntity(post.category),
                viewCount = post.viewCount,
                commentCount = commentCount,
                attachments = attachments,
                createdAt = post.createdAt,
                updatedAt = post.updatedAt
            )
        }
    }
}

data class PostSummaryDto(
    val id: Long,
    val title: String,
    val author: UserSummaryDto,
    val category: CategorySummaryDto,
    val viewCount: Int,
    val commentCount: Long,
    val createdAt: LocalDateTime
) {
    companion object {
        fun fromEntity(post: Post, commentCount: Long = 0): PostSummaryDto {
            return PostSummaryDto(
                id = post.id,
                title = post.title,
                author = UserSummaryDto.fromEntity(post.author),
                category = CategorySummaryDto.fromEntity(post.category),
                viewCount = post.viewCount,
                commentCount = commentCount,
                createdAt = post.createdAt
            )
        }
    }
}

data class UserSummaryDto(
    val id: Long,
    val username: String
) {
    companion object {
        fun fromEntity(user: com.example.board.entity.User): UserSummaryDto {
            return UserSummaryDto(
                id = user.id,
                username = user.username
            )
        }
    }
}

data class CategorySummaryDto(
    val id: Long,
    val name: String
) {
    companion object {
        fun fromEntity(category: Category): CategorySummaryDto {
            return CategorySummaryDto(
                id = category.id,
                name = category.name
            )
        }
    }
}

// Pagination DTO
data class PostPageResponse(
    val content: List<PostSummaryDto>,
    val totalElements: Long,
    val totalPages: Int,
    val currentPage: Int,
    val size: Int,
    val hasNext: Boolean,
    val hasPrevious: Boolean
)
