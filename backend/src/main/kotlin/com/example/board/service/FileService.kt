package com.example.board.service

import com.example.board.dto.AttachmentDto
import com.example.board.entity.Attachment
import com.example.board.entity.Role
import com.example.board.entity.User
import com.example.board.exception.BadRequestException
import com.example.board.exception.ForbiddenException
import com.example.board.exception.ResourceNotFoundException
import com.example.board.repository.AttachmentRepository
import com.example.board.repository.PostRepository
import org.springframework.beans.factory.annotation.Value
import org.springframework.core.io.Resource
import org.springframework.core.io.UrlResource
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import org.springframework.web.multipart.MultipartFile
import java.net.MalformedURLException
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.Paths
import java.nio.file.StandardCopyOption
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.*

@Service
class FileService(
    private val attachmentRepository: AttachmentRepository,
    private val postRepository: PostRepository
) {

    @Value("\${file.upload-dir}")
    private lateinit var uploadDir: String

    @Value("\${file.max-size}")
    private var maxFileSize: Long = 10485760 // 10MB

    @Value("\${file.allowed-extensions}")
    private lateinit var allowedExtensions: String

    private val allowedExtList by lazy {
        allowedExtensions.split(",").map { it.trim().lowercase() }
    }

    private fun getUploadPath(): Path {
        val path = Paths.get(uploadDir).toAbsolutePath().normalize()
        if (!Files.exists(path)) {
            Files.createDirectories(path)
        }
        return path
    }

    @Transactional
    fun uploadFile(postId: Long, file: MultipartFile, uploadedBy: User): AttachmentDto {
        // Validate post exists and user has permission
        val post = postRepository.findById(postId)
            .orElseThrow { ResourceNotFoundException("Post not found with id: $postId") }

        if (post.author.id != uploadedBy.id && uploadedBy.role == Role.USER) {
            throw ForbiddenException("You don't have permission to upload files to this post")
        }

        // Validate file
        if (file.isEmpty) {
            throw BadRequestException("File is empty")
        }

        if (file.size > maxFileSize) {
            throw BadRequestException("File size exceeds maximum limit of ${maxFileSize / 1024 / 1024}MB")
        }

        val originalFilename = file.originalFilename ?: "unknown"
        val extension = originalFilename.substringAfterLast(".", "").lowercase()

        if (extension.isEmpty() || !allowedExtList.contains(extension)) {
            throw BadRequestException("File type not allowed. Allowed types: ${allowedExtList.joinToString(", ")}")
        }

        // Create directory structure: uploads/yyyy/MM/dd/
        val now = LocalDate.now()
        val datePath = now.format(DateTimeFormatter.ofPattern("yyyy/MM/dd"))
        val targetDir = getUploadPath().resolve(datePath)
        Files.createDirectories(targetDir)

        // Generate unique filename
        val storedFilename = "${UUID.randomUUID()}.${extension}"
        val targetPath = targetDir.resolve(storedFilename)

        // Save file
        Files.copy(file.inputStream, targetPath, StandardCopyOption.REPLACE_EXISTING)

        // Save attachment record
        val attachment = Attachment(
            fileName = originalFilename,
            storedFileName = storedFilename,
            filePath = "$datePath/$storedFilename",
            fileSize = file.size,
            fileType = file.contentType ?: "application/octet-stream",
            post = post
        )

        val savedAttachment = attachmentRepository.save(attachment)
        return AttachmentDto.fromEntity(savedAttachment)
    }

    @Transactional(readOnly = true)
    fun getAttachmentsByPostId(postId: Long): List<AttachmentDto> {
        return attachmentRepository.findByPostId(postId).map { AttachmentDto.fromEntity(it) }
    }

    @Transactional(readOnly = true)
    fun loadFileAsResource(attachmentId: Long): Pair<Resource, String> {
        val attachment = attachmentRepository.findById(attachmentId)
            .orElseThrow { ResourceNotFoundException("Attachment not found with id: $attachmentId") }

        val filePath = getUploadPath().resolve(attachment.filePath)
        return try {
            val resource = UrlResource(filePath.toUri())
            if (resource.exists() && resource.isReadable) {
                Pair(resource, attachment.fileName)
            } else {
                throw ResourceNotFoundException("File not found or not readable")
            }
        } catch (e: MalformedURLException) {
            throw ResourceNotFoundException("File not found")
        }
    }

    @Transactional
    fun deleteAttachment(attachmentId: Long, currentUser: User) {
        val attachment = attachmentRepository.findById(attachmentId)
            .orElseThrow { ResourceNotFoundException("Attachment not found with id: $attachmentId") }

        // Only ADMIN can delete attachments
        if (currentUser.role != Role.ADMIN) {
            throw ForbiddenException("Only administrators can delete attachments")
        }

        // Delete physical file
        val filePath = getUploadPath().resolve(attachment.filePath)
        try {
            Files.deleteIfExists(filePath)
        } catch (e: Exception) {
            // Log error but continue to delete database record
        }

        // Delete database record
        attachmentRepository.delete(attachment)
    }

    @Transactional
    fun deleteAttachmentsByPostId(postId: Long) {
        val attachments = attachmentRepository.findByPostId(postId)
        attachments.forEach { attachment ->
            val filePath = getUploadPath().resolve(attachment.filePath)
            try {
                Files.deleteIfExists(filePath)
            } catch (e: Exception) {
                // Log error but continue
            }
        }
        attachmentRepository.deleteByPostId(postId)
    }
}
