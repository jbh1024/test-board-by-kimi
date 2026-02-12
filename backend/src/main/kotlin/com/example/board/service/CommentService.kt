package com.example.board.service

import com.example.board.dto.CommentCreateRequest
import com.example.board.dto.CommentDto
import com.example.board.dto.CommentUpdateRequest
import com.example.board.entity.Comment
import com.example.board.entity.Role
import com.example.board.entity.User
import com.example.board.exception.ForbiddenException
import com.example.board.exception.ResourceNotFoundException
import com.example.board.repository.CommentRepository
import com.example.board.repository.PostRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class CommentService(
    private val commentRepository: CommentRepository,
    private val postRepository: PostRepository
) {

    @Transactional(readOnly = true)
    fun getCommentsByPostId(postId: Long): List<CommentDto> {
        // Verify post exists
        if (!postRepository.existsById(postId)) {
            throw ResourceNotFoundException("Post not found with id: $postId")
        }

        return commentRepository.findByPostId(postId).map { CommentDto.fromEntity(it) }
    }

    @Transactional
    fun createComment(postId: Long, request: CommentCreateRequest, author: User): CommentDto {
        val post = postRepository.findById(postId)
            .orElseThrow { ResourceNotFoundException("Post not found with id: $postId") }

        val comment = Comment(
            content = request.content,
            author = author,
            post = post
        )

        val savedComment = commentRepository.save(comment)
        return CommentDto.fromEntity(savedComment)
    }

    @Transactional
    fun updateComment(
        postId: Long,
        commentId: Long,
        request: CommentUpdateRequest,
        currentUser: User
    ): CommentDto {
        val comment = commentRepository.findById(commentId)
            .orElseThrow { ResourceNotFoundException("Comment not found with id: $commentId") }

        // Verify comment belongs to the post
        if (comment.post.id != postId) {
            throw ResourceNotFoundException("Comment not found in this post")
        }

        // Check permission (author, MANAGER, or ADMIN)
        if (comment.author.id != currentUser.id && currentUser.role == Role.USER) {
            throw ForbiddenException("You don't have permission to update this comment")
        }

        comment.content = request.content
        val updatedComment = commentRepository.save(comment)
        return CommentDto.fromEntity(updatedComment)
    }

    @Transactional
    fun deleteComment(postId: Long, commentId: Long, currentUser: User) {
        val comment = commentRepository.findById(commentId)
            .orElseThrow { ResourceNotFoundException("Comment not found with id: $commentId") }

        // Verify comment belongs to the post
        if (comment.post.id != postId) {
            throw ResourceNotFoundException("Comment not found in this post")
        }

        // Only ADMIN can delete comments
        if (currentUser.role != Role.ADMIN) {
            throw ForbiddenException("Only administrators can delete comments")
        }

        commentRepository.delete(comment)
    }

    @Transactional(readOnly = true)
    fun getCommentCountByPostId(postId: Long): Long {
        return commentRepository.countByPostId(postId)
    }
}
