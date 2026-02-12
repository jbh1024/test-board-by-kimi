package com.example.board.controller.file

import com.example.board.dto.AttachmentDto
import com.example.board.entity.User
import com.example.board.service.FileService
import org.springframework.core.io.Resource
import org.springframework.http.HttpHeaders
import org.springframework.http.MediaType
import org.springframework.http.ResponseEntity
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.web.bind.annotation.*
import org.springframework.web.multipart.MultipartFile
import jakarta.servlet.http.HttpServletRequest

@RestController
@RequestMapping("/files")
class FileController(
    private val fileService: FileService
) {

    @PostMapping("/upload")
    @PreAuthorize("hasAnyRole('USER', 'MANAGER', 'ADMIN')")
    fun uploadFile(
        @RequestParam("file") file: MultipartFile,
        @RequestParam("postId") postId: Long,
        @AuthenticationPrincipal user: User
    ): ResponseEntity<AttachmentDto> {
        val attachment = fileService.uploadFile(postId, file, user)
        return ResponseEntity.ok(attachment)
    }

    @GetMapping("/post/{postId}")
    fun getAttachmentsByPostId(@PathVariable postId: Long): ResponseEntity<List<AttachmentDto>> {
        val attachments = fileService.getAttachmentsByPostId(postId)
        return ResponseEntity.ok(attachments)
    }

    @GetMapping("/{attachmentId}/download")
    fun downloadFile(
        @PathVariable attachmentId: Long,
        request: HttpServletRequest
    ): ResponseEntity<Resource> {
        val (resource, fileName) = fileService.loadFileAsResource(attachmentId)

        // Determine content type
        val contentType = try {
            request.servletContext.getMimeType(resource.file.absolutePath)
        } catch (e: Exception) {
            "application/octet-stream"
        } ?: "application/octet-stream"

        return ResponseEntity.ok()
            .contentType(MediaType.parseMediaType(contentType))
            .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"$fileName\"")
            .body(resource)
    }

    @DeleteMapping("/{attachmentId}")
    @PreAuthorize("hasRole('ADMIN')")
    fun deleteAttachment(
        @PathVariable attachmentId: Long,
        @AuthenticationPrincipal currentUser: User
    ): ResponseEntity<Void> {
        fileService.deleteAttachment(attachmentId, currentUser)
        return ResponseEntity.noContent().build()
    }
}
