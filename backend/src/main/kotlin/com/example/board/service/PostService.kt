package com.example.board.service

import com.example.board.dto.*
import com.example.board.entity.Post
import com.example.board.entity.Role
import com.example.board.entity.User
import com.example.board.exception.ForbiddenException
import com.example.board.exception.ResourceNotFoundException
import com.example.board.repository.AttachmentRepository
import com.example.board.repository.CommentRepository
import com.example.board.repository.PostRepository
import org.springframework.data.domain.PageRequest
import org.springframework.data.domain.Pageable
import org.springframework.data.domain.Sort
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class PostService(
    private val postRepository: PostRepository,
    private val commentRepository: CommentRepository,
    private val attachmentRepository: AttachmentRepository,
    private val categoryService: CategoryService
) {

    @Transactional(readOnly = true)
    fun getAllPosts(page: Int, size: Int): PostPageResponse {
        val pageable: Pageable = PageRequest.of(page, size, Sort.by("createdAt").descending())
        val posts = postRepository.findAllWithAuthorAndCategory(pageable)

        return PostPageResponse(
            content = posts.content.map { post ->
                val commentCount = commentRepository.countByPostId(post.id)
                PostSummaryDto.fromEntity(post, commentCount)
            },
            totalElements = posts.totalElements,
            totalPages = posts.totalPages,
            currentPage = posts.number,
            size = posts.size,
            hasNext = posts.hasNext(),
            hasPrevious = posts.hasPrevious()
        )
    }

    @Transactional(readOnly = true)
    fun getPostsByCategory(categoryId: Long, page: Int, size: Int): PostPageResponse {
        val pageable: Pageable = PageRequest.of(page, size, Sort.by("createdAt").descending())
        val posts = postRepository.findByCategoryId(categoryId, pageable)

        return PostPageResponse(
            content = posts.content.map { post ->
                val commentCount = commentRepository.countByPostId(post.id)
                PostSummaryDto.fromEntity(post, commentCount)
            },
            totalElements = posts.totalElements,
            totalPages = posts.totalPages,
            currentPage = posts.number,
            size = posts.size,
            hasNext = posts.hasNext(),
            hasPrevious = posts.hasPrevious()
        )
    }

    @Transactional(readOnly = true)
    fun searchPosts(keyword: String, page: Int, size: Int): PostPageResponse {
        val pageable: Pageable = PageRequest.of(page, size, Sort.by("createdAt").descending())
        val posts = postRepository.searchByKeyword(keyword, pageable)

        return PostPageResponse(
            content = posts.content.map { post ->
                val commentCount = commentRepository.countByPostId(post.id)
                PostSummaryDto.fromEntity(post, commentCount)
            },
            totalElements = posts.totalElements,
            totalPages = posts.totalPages,
            currentPage = posts.number,
            size = posts.size,
            hasNext = posts.hasNext(),
            hasPrevious = posts.hasPrevious()
        )
    }

    @Transactional(readOnly = true)
    fun getPostById(id: Long): PostDto {
        val post = postRepository.findByIdWithAuthorAndCategory(id)
            ?: throw ResourceNotFoundException("Post not found with id: $id")
        
        val commentCount = commentRepository.countByPostId(id)
        val attachments = attachmentRepository.findByPostId(id).map { AttachmentDto.fromEntity(it) }
        return PostDto.fromEntity(post, commentCount, attachments)
    }

    @Transactional
    fun createPost(request: PostCreateRequest, author: User): PostDto {
        val category = categoryService.getCategoryEntityById(request.categoryId)

        val post = Post(
            title = request.title,
            content = request.content,
            author = author,
            category = category
        )

        val savedPost = postRepository.save(post)
        return PostDto.fromEntity(savedPost)
    }

    @Transactional
    fun updatePost(id: Long, request: PostUpdateRequest, currentUser: User): PostDto {
        val post = postRepository.findByIdWithAuthorAndCategory(id)
            ?: throw ResourceNotFoundException("Post not found with id: $id")

        // Check permission (author, MANAGER, or ADMIN)
        if (post.author.id != currentUser.id && currentUser.role == Role.USER) {
            throw ForbiddenException("You don't have permission to update this post")
        }

        val category = categoryService.getCategoryEntityById(request.categoryId)

        post.title = request.title
        post.content = request.content
        post.category = category

        val updatedPost = postRepository.save(post)
        val commentCount = commentRepository.countByPostId(id)
        return PostDto.fromEntity(updatedPost, commentCount)
    }

    @Transactional
    fun deletePost(id: Long, currentUser: User, fileService: FileService) {
        val post = postRepository.findById(id)
            .orElseThrow { ResourceNotFoundException("Post not found with id: $id") }

        // Only ADMIN can delete posts
        if (currentUser.role != Role.ADMIN) {
            throw ForbiddenException("Only administrators can delete posts")
        }

        // Delete attachments first
        fileService.deleteAttachmentsByPostId(id)

        postRepository.delete(post)
    }

    @Transactional
    fun increaseViewCount(id: Long) {
        postRepository.increaseViewCount(id)
    }
}
