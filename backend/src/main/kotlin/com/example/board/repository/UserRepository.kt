package com.example.board.repository

import com.example.board.entity.User
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import java.time.LocalDateTime
import java.util.Optional

@Repository
interface UserRepository : JpaRepository<User, Long> {
    fun findByEmail(email: String): Optional<User>
    fun existsByEmail(email: String): Boolean
    override fun findAll(pageable: Pageable): Page<User>
    fun findByCreatedAtAfter(date: LocalDateTime, pageable: Pageable): Page<User>
}
