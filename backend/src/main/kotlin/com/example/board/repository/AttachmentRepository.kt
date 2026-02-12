package com.example.board.repository

import com.example.board.entity.Attachment
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

@Repository
interface AttachmentRepository : JpaRepository<Attachment, Long> {
    fun findByPostId(postId: Long): List<Attachment>
    fun deleteByPostId(postId: Long)
}
