package com.example.board.service

import com.example.board.dto.*
import com.example.board.entity.Category
import com.example.board.exception.ConflictException
import com.example.board.exception.ResourceNotFoundException
import com.example.board.repository.CategoryRepository
import com.example.board.repository.PostRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class CategoryService(
    private val categoryRepository: CategoryRepository,
    private val postRepository: PostRepository
) {

    @Transactional(readOnly = true)
    fun getAllCategories(): List<CategoryDto> {
        return categoryRepository.findAll().map { category ->
            val postCount = postRepository.countByCategoryId(category.id)
            CategoryDto.fromEntity(category, postCount)
        }
    }

    @Transactional(readOnly = true)
    fun getCategoryById(id: Long): CategoryDto {
        val category = categoryRepository.findById(id)
            .orElseThrow { ResourceNotFoundException("Category not found with id: $id") }
        val postCount = postRepository.countByCategoryId(id)
        return CategoryDto.fromEntity(category, postCount)
    }

    @Transactional(readOnly = true)
    fun getCategoryEntityById(id: Long): Category {
        return categoryRepository.findById(id)
            .orElseThrow { ResourceNotFoundException("Category not found with id: $id") }
    }

    @Transactional
    fun createCategory(request: CategoryCreateRequest): CategoryDto {
        if (categoryRepository.existsByName(request.name)) {
            throw ConflictException("Category with name '${request.name}' already exists")
        }

        val category = Category(
            name = request.name,
            description = request.description
        )

        val savedCategory = categoryRepository.save(category)
        return CategoryDto.fromEntity(savedCategory)
    }

    @Transactional
    fun updateCategory(id: Long, request: CategoryUpdateRequest): CategoryDto {
        val category = categoryRepository.findById(id)
            .orElseThrow { ResourceNotFoundException("Category not found with id: $id") }

        // Check if another category has the same name
        val existingCategory = categoryRepository.findAll()
            .find { it.name == request.name && it.id != id }
        
        if (existingCategory != null) {
            throw ConflictException("Category with name '${request.name}' already exists")
        }

        val updatedCategory = category.copy(
            name = request.name,
            description = request.description
        )

        val savedCategory = categoryRepository.save(updatedCategory)
        val postCount = postRepository.countByCategoryId(id)
        return CategoryDto.fromEntity(savedCategory, postCount)
    }

    @Transactional
    fun deleteCategory(id: Long) {
        if (!categoryRepository.existsById(id)) {
            throw ResourceNotFoundException("Category not found with id: $id")
        }
        
        val postCount = postRepository.countByCategoryId(id)
        if (postCount > 0) {
            throw ConflictException("Cannot delete category with existing posts")
        }
        
        categoryRepository.deleteById(id)
    }
}
