package com.example.board.dto

import com.example.board.entity.Comment
import jakarta.validation.constraints.NotBlank
import java.time.LocalDateTime

// Request DTOs
data class CommentCreateRequest(
    @field:NotBlank(message = "Comment content is required")
    val content: String
)

data class CommentUpdateRequest(
    @field:NotBlank(message = "Comment content is required")
    val content: String
)

// Response DTOs
data class CommentDto(
    val id: Long,
    val content: String,
    val author: UserSummaryDto,
    val createdAt: LocalDateTime,
    val updatedAt: LocalDateTime
) {
    companion object {
        fun fromEntity(comment: Comment): CommentDto {
            return CommentDto(
                id = comment.id,
                content = comment.content,
                author = UserSummaryDto.fromEntity(comment.author),
                createdAt = comment.createdAt,
                updatedAt = comment.updatedAt
            )
        }
    }
}
