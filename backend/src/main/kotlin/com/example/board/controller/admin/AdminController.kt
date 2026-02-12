package com.example.board.controller.admin

import com.example.board.dto.*
import com.example.board.entity.Role
import com.example.board.entity.User
import com.example.board.service.AdminService
import org.springframework.http.ResponseEntity
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/admin")
@PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
class AdminController(
    private val adminService: AdminService
) {

    // User Management
    @GetMapping("/users")
    fun getAllUsers(): ResponseEntity<List<UserListDto>> {
        val users = adminService.getAllUsers()
        return ResponseEntity.ok(users)
    }

    @PutMapping("/users/{userId}/role")
    @PreAuthorize("hasRole('ADMIN')")
    fun updateUserRole(
        @PathVariable userId: Long,
        @RequestBody request: UpdateUserRoleRequest,
        @AuthenticationPrincipal currentUser: User
    ): ResponseEntity<UserListDto> {
        val user = adminService.updateUserRole(userId, request.role, currentUser)
        return ResponseEntity.ok(user)
    }

    @DeleteMapping("/users/{userId}")
    @PreAuthorize("hasRole('ADMIN')")
    fun deleteUser(
        @PathVariable userId: Long,
        @AuthenticationPrincipal currentUser: User
    ): ResponseEntity<Void> {
        adminService.deleteUser(userId, currentUser)
        return ResponseEntity.noContent().build()
    }

    // Statistics
    @GetMapping("/statistics")
    fun getStatistics(): ResponseEntity<DashboardStatistics> {
        val statistics = adminService.getDashboardStatistics()
        return ResponseEntity.ok(statistics)
    }
}
