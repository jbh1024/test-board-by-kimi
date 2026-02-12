package com.example.board.dto

import com.example.board.entity.Category
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size

// Request DTOs
data class CategoryCreateRequest(
    @field:NotBlank(message = "Category name is required")
    @field:Size(min = 2, max = 50, message = "Category name must be between 2 and 50 characters")
    val name: String,

    val description: String? = null
)

data class CategoryUpdateRequest(
    @field:NotBlank(message = "Category name is required")
    @field:Size(min = 2, max = 50, message = "Category name must be between 2 and 50 characters")
    val name: String,

    val description: String? = null
)

// Response DTOs
data class CategoryDto(
    val id: Long,
    val name: String,
    val description: String?,
    val postCount: Long = 0
) {
    companion object {
        fun fromEntity(category: Category, postCount: Long = 0): CategoryDto {
            return CategoryDto(
                id = category.id,
                name = category.name,
                description = category.description,
                postCount = postCount
            )
        }
    }
}
