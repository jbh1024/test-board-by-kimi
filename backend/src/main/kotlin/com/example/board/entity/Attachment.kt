package com.example.board.entity

import jakarta.persistence.*
import java.time.LocalDateTime

@Entity
@Table(name = "attachments")
data class Attachment(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0,

    @Column(name = "file_name", nullable = false)
    val fileName: String,

    @Column(name = "stored_file_name", nullable = false)
    val storedFileName: String,

    @Column(name = "file_path", nullable = false)
    val filePath: String,

    @Column(name = "file_size", nullable = false)
    val fileSize: Long,

    @Column(name = "file_type", nullable = false)
    val fileType: String,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "post_id", nullable = false)
    val post: Post,

    @Column(name = "created_at", nullable = false, updatable = false)
    val createdAt: LocalDateTime = LocalDateTime.now()
)
