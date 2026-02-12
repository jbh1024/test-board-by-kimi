package com.example.board.dto

import com.example.board.entity.Attachment
import java.time.LocalDateTime

data class AttachmentDto(
    val id: Long,
    val fileName: String,
    val fileSize: Long,
    val fileType: String,
    val createdAt: LocalDateTime
) {
    companion object {
        fun fromEntity(attachment: Attachment): AttachmentDto {
            return AttachmentDto(
                id = attachment.id,
                fileName = attachment.fileName,
                fileSize = attachment.fileSize,
                fileType = attachment.fileType,
                createdAt = attachment.createdAt
            )
        }
    }
}

fun Long.formatFileSize(): String {
    val kb = 1024L
    val mb = kb * 1024
    val gb = mb * 1024

    return when {
        this < kb -> "$this B"
        this < mb -> String.format("%.1f KB", this / kb.toDouble())
        this < gb -> String.format("%.1f MB", this / mb.toDouble())
        else -> String.format("%.1f GB", this / gb.toDouble())
    }
}
