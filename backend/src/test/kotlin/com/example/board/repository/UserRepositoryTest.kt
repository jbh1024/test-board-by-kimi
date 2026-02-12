package com.example.board.repository

import com.example.board.entity.Role
import com.example.board.entity.User
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager
import org.springframework.test.context.ActiveProfiles

@DataJpaTest
@ActiveProfiles("test")
@DisplayName("UserRepository 테스트")
class UserRepositoryTest {

    @Autowired
    private lateinit var userRepository: UserRepository

    @Autowired
    private lateinit var entityManager: TestEntityManager

    @BeforeEach
    fun setUp() {
        // Clean up before each test
        userRepository.deleteAll()
    }

    @Test
    @DisplayName("사용자 저장 테스트")
    fun `save should persist user`() {
        // given
        val user = User(
            email = "test@example.com",
            password = "password123",
            username = "TestUser",
            role = Role.USER
        )

        // when
        val savedUser = userRepository.save(user)

        // then
        assertThat(savedUser.id).isNotNull()
        assertThat(savedUser.email).isEqualTo("test@example.com")
        assertThat(savedUser.username).isEqualTo("TestUser")
        assertThat(savedUser.role).isEqualTo(Role.USER)
    }

    @Test
    @DisplayName("이메일로 사용자 조회 테스트")
    fun `findByEmail should return user when exists`() {
        // given
        val user = User(
            email = "test@example.com",
            password = "password123",
            username = "TestUser",
            role = Role.USER
        )
        userRepository.save(user)
        entityManager.flush()
        entityManager.clear()

        // when
        val foundUser = userRepository.findByEmail("test@example.com")

        // then
        assertThat(foundUser).isPresent
        assertThat(foundUser.get().username).isEqualTo("TestUser")
    }

    @Test
    @DisplayName("존재하지 않는 이메일 조회 시 빈 Optional 반환")
    fun `findByEmail should return empty when user not exists`() {
        // when
        val foundUser = userRepository.findByEmail("nonexistent@example.com")

        // then
        assertThat(foundUser).isEmpty
    }

    @Test
    @DisplayName("이메일 존재 여부 확인 테스트")
    fun `existsByEmail should return true when user exists`() {
        // given
        val user = User(
            email = "test@example.com",
            password = "password123",
            username = "TestUser",
            role = Role.USER
        )
        userRepository.save(user)

        // when & then
        assertThat(userRepository.existsByEmail("test@example.com")).isTrue
        assertThat(userRepository.existsByEmail("other@example.com")).isFalse
    }

    @Test
    @DisplayName("모든 사용자 조회 테스트")
    fun `findAll should return all users`() {
        // given
        val user1 = User(email = "user1@example.com", password = "pass", username = "User1", role = Role.USER)
        val user2 = User(email = "user2@example.com", password = "pass", username = "User2", role = Role.USER)
        userRepository.save(user1)
        userRepository.save(user2)

        // when
        val users = userRepository.findAll()

        // then
        assertThat(users).hasSize(2)
    }

    @Test
    @DisplayName("사용자 삭제 테스트")
    fun `delete should remove user`() {
        // given
        val user = User(
            email = "test@example.com",
            password = "password123",
            username = "TestUser",
            role = Role.USER
        )
        val savedUser = userRepository.save(user)

        // when
        userRepository.deleteById(savedUser.id)

        // then
        assertThat(userRepository.findById(savedUser.id)).isEmpty
    }
}
