package com.example.board.config

import com.example.board.entity.Role
import com.example.board.entity.User
import com.example.board.repository.UserRepository
import org.slf4j.LoggerFactory
import org.springframework.boot.CommandLineRunner
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Component
import java.security.SecureRandom

@Component
class DataInitializer(
    private val userRepository: UserRepository,
    private val passwordEncoder: PasswordEncoder
) : CommandLineRunner {

    private val logger = LoggerFactory.getLogger(DataInitializer::class.java)
    private val random = SecureRandom()

    override fun run(vararg args: String?) {
        logger.info("=== Data Initialization Started ===")
        // 관리자 계정 생성
        createAdminUser()
        // 테스트용 일반 사용자 계정 생성
        createTestUser()
    }

    private fun createAdminUser() {
        val adminEmail = "admin@test.com"
        
        if (!userRepository.existsByEmail(adminEmail)) {

            val adminUser = User(
                email = adminEmail,
                password = passwordEncoder.encode("111111"),
                username = "관리자",
                role = Role.ADMIN
            )
            userRepository.save(adminUser)
            logger.info("✅ Admin user created: $adminEmail")
        } else {
            logger.info("ℹ️ Admin user already exists: $adminEmail")
        }
    }

    private fun createTestUser() {
        val testEmail = "user@test.com"
        
        if (!userRepository.existsByEmail(testEmail)) {

            val testUser = User(
                email = testEmail,
                password = passwordEncoder.encode("111111"),
                username = "테스트사용자",
                role = Role.USER
            )
            userRepository.save(testUser)
            logger.info("✅ Test user created: $testEmail")
        } else {
            logger.info("ℹ️ Test user already exists: $testEmail")
        }
    }
}
