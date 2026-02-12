package com.example.board.controller.board

import com.example.board.dto.CommentCreateRequest
import com.example.board.dto.CommentDto
import com.example.board.dto.CommentUpdateRequest
import com.example.board.entity.User
import com.example.board.service.CommentService
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/posts/{postId}/comments")
class CommentController(
    private val commentService: CommentService
) {

    @GetMapping
    fun getCommentsByPostId(@PathVariable postId: Long): ResponseEntity<List<CommentDto>> {
        val comments = commentService.getCommentsByPostId(postId)
        return ResponseEntity.ok(comments)
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('USER', 'MANAGER', 'ADMIN')")
    fun createComment(
        @PathVariable postId: Long,
        @Valid @RequestBody request: CommentCreateRequest,
        @AuthenticationPrincipal author: User
    ): ResponseEntity<CommentDto> {
        val comment = commentService.createComment(postId, request, author)
        return ResponseEntity.status(HttpStatus.CREATED).body(comment)
    }

    @PutMapping("/{commentId}")
    @PreAuthorize("hasAnyRole('USER', 'MANAGER', 'ADMIN')")
    fun updateComment(
        @PathVariable postId: Long,
        @PathVariable commentId: Long,
        @Valid @RequestBody request: CommentUpdateRequest,
        @AuthenticationPrincipal currentUser: User
    ): ResponseEntity<CommentDto> {
        val comment = commentService.updateComment(postId, commentId, request, currentUser)
        return ResponseEntity.ok(comment)
    }

    @DeleteMapping("/{commentId}")
    @PreAuthorize("hasRole('ADMIN')")
    fun deleteComment(
        @PathVariable postId: Long,
        @PathVariable commentId: Long,
        @AuthenticationPrincipal currentUser: User
    ): ResponseEntity<Void> {
        commentService.deleteComment(postId, commentId, currentUser)
        return ResponseEntity.noContent().build()
    }
}
