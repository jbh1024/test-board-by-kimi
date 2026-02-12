package com.example.board.controller.board

import com.example.board.dto.*
import com.example.board.entity.User
import com.example.board.service.FileService
import com.example.board.service.PostService
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/posts")
class PostController(
    private val postService: PostService,
    private val fileService: FileService
) {

    @GetMapping
    fun getAllPosts(
        @RequestParam(defaultValue = "0") page: Int,
        @RequestParam(defaultValue = "10") size: Int,
        @RequestParam(required = false) categoryId: Long?,
        @RequestParam(required = false) keyword: String?
    ): ResponseEntity<PostPageResponse> {
        val posts = when {
            !keyword.isNullOrBlank() -> postService.searchPosts(keyword, page, size)
            categoryId != null -> postService.getPostsByCategory(categoryId, page, size)
            else -> postService.getAllPosts(page, size)
        }
        return ResponseEntity.ok(posts)
    }

    @GetMapping("/{id}")
    fun getPostById(@PathVariable id: Long): ResponseEntity<PostDto> {
        val post = postService.getPostById(id)
        postService.increaseViewCount(id)
        return ResponseEntity.ok(post)
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('USER', 'MANAGER', 'ADMIN')")
    fun createPost(
        @Valid @RequestBody request: PostCreateRequest,
        @AuthenticationPrincipal author: User
    ): ResponseEntity<PostDto> {
        val post = postService.createPost(request, author)
        return ResponseEntity.status(HttpStatus.CREATED).body(post)
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('USER', 'MANAGER', 'ADMIN')")
    fun updatePost(
        @PathVariable id: Long,
        @Valid @RequestBody request: PostUpdateRequest,
        @AuthenticationPrincipal currentUser: User
    ): ResponseEntity<PostDto> {
        val post = postService.updatePost(id, request, currentUser)
        return ResponseEntity.ok(post)
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    fun deletePost(
        @PathVariable id: Long,
        @AuthenticationPrincipal currentUser: User
    ): ResponseEntity<Void> {
        postService.deletePost(id, currentUser, fileService)
        return ResponseEntity.noContent().build()
    }
}
