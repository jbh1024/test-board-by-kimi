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
    
    // 생성된 비밀번호를 저장 (서버 로그에서 확인 가능)
    companion object {
        var adminPassword: String? = null
        var testUserPassword: String? = null
    }

    override fun run(vararg args: String?) {
        logger.info("=== Data Initialization Started ===")
        
        // 관리자 계정 생성
        createAdminUser()
        
        // 테스트용 일반 사용자 계정 생성
        createTestUser()
        
        logger.info("=== Data Initialization Completed ===")
        logger.info("")
        logger.info("╔══════════════════════════════════════════════════════════╗")
        logger.info("║              생성된 계정 정보 (비밀번호는 변경하세요)              ║")
        logger.info("╠══════════════════════════════════════════════════════════╣")
        adminPassword?.let {
            logger.info("║  관리자: admin@test.com / $it        ║")
        }
        testUserPassword?.let {
            logger.info("║  테스트: user@test.com / $it                      ║")
        }
        logger.info("╚══════════════════════════════════════════════════════════╝")
        logger.info("")
    }

    private fun createAdminUser() {
        val adminEmail = "admin@test.com"
        
        if (!userRepository.existsByEmail(adminEmail)) {
            val randomPassword = generateRandomPassword()
            adminPassword = randomPassword
            
            val adminUser = User(
                email = adminEmail,
                password = passwordEncoder.encode(randomPassword),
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
            val randomPassword = generateRandomPassword()
            testUserPassword = randomPassword
            
            val testUser = User(
                email = testEmail,
                password = passwordEncoder.encode(randomPassword),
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
