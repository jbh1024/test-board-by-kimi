package com.example.board.repository

import com.example.board.entity.Comment
import org.springframework.data.jpa.repository.EntityGraph
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import org.springframework.stereotype.Repository
import java.time.LocalDateTime

@Repository
interface CommentRepository : JpaRepository<Comment, Long> {

    @EntityGraph(attributePaths = ["author"])
    @Query("SELECT c FROM Comment c WHERE c.post.id = :postId ORDER BY c.createdAt ASC")
    fun findByPostId(@Param("postId") postId: Long): List<Comment>

    fun countByPostId(postId: Long): Long
    
    fun countByAuthorId(authorId: Long): Long
    
    fun countByCreatedAtAfter(date: LocalDateTime): Long
}