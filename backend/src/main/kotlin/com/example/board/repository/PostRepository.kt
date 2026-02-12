package com.example.board.repository

import com.example.board.entity.Post
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.EntityGraph
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Modifying
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import org.springframework.stereotype.Repository
import java.time.LocalDateTime

@Repository
interface PostRepository : JpaRepository<Post, Long> {

    @EntityGraph(attributePaths = ["author", "category"])
    @Query("SELECT p FROM Post p ORDER BY p.createdAt DESC")
    fun findAllWithAuthorAndCategory(pageable: Pageable): Page<Post>

    @EntityGraph(attributePaths = ["author", "category"])
    @Query("SELECT p FROM Post p WHERE p.category.id = :categoryId ORDER BY p.createdAt DESC")
    fun findByCategoryId(@Param("categoryId") categoryId: Long, pageable: Pageable): Page<Post>

    @EntityGraph(attributePaths = ["author", "category"])
    @Query("""
        SELECT p FROM Post p 
        WHERE p.title LIKE %:keyword% OR p.content LIKE %:keyword% 
        ORDER BY p.createdAt DESC
    """)
    fun searchByKeyword(@Param("keyword") keyword: String, pageable: Pageable): Page<Post>

    @EntityGraph(attributePaths = ["author", "category"])
    @Query("SELECT p FROM Post p WHERE p.id = :id")
    fun findByIdWithAuthorAndCategory(@Param("id") id: Long): Post?

    @Modifying
    @Query("UPDATE Post p SET p.viewCount = p.viewCount + 1 WHERE p.id = :id")
    fun increaseViewCount(@Param("id") id: Long)

    fun countByCategoryId(categoryId: Long): Long
    
    fun countByAuthorId(authorId: Long): Long
    
    fun countByCreatedAtAfter(date: LocalDateTime): Long
    
    fun countByCreatedAtBetween(startDate: LocalDateTime, endDate: LocalDateTime): Long
}