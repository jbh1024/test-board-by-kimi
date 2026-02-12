package com.example.board.integration

import com.example.board.dto.PostCreateRequest
import com.example.board.entity.Category
import com.example.board.entity.Role
import com.example.board.entity.User
import com.example.board.repository.CategoryRepository
import com.example.board.repository.PostRepository
import com.example.board.repository.UserRepository
import com.example.board.security.JwtUtil
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.test.mock.mockito.MockBean
import org.springframework.boot.test.web.client.TestRestTemplate
import org.springframework.http.*
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.test.context.ActiveProfiles
import org.mockito.kotlin.any
import org.mockito.kotlin.whenever

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
@DisplayName("게시판 통합 테스트")
class PostIntegrationTest {

    @Autowired
    private lateinit var restTemplate: TestRestTemplate

    @Autowired
    private lateinit var userRepository: UserRepository

    @Autowired
    private lateinit var postRepository: PostRepository

    @Autowired
    private lateinit var categoryRepository: CategoryRepository

    @Autowired
    private lateinit var passwordEncoder: PasswordEncoder

    @MockBean
    private lateinit var jwtUtil: JwtUtil

    private lateinit var testUser: User
    private lateinit var adminUser: User
    private lateinit var testCategory: Category

    @BeforeEach
    fun setUp() {
        postRepository.deleteAll()
        categoryRepository.deleteAll()
        userRepository.deleteAll()

        // 테스트 사용자 생성
        testUser = userRepository.save(
            User(
                email = "user@example.com",
                password = passwordEncoder.encode("password"),
                username = "TestUser",
                role = Role.USER
            )
        )

        adminUser = userRepository.save(
            User(
                email = "admin@example.com",
                password = passwordEncoder.encode("password"),
                username = "Admin",
                role = Role.ADMIN
            )
        )

        // 테스트 카테고리 생성
        testCategory = categoryRepository.save(
            Category(name = "TestCategory", description = "Test")
        )

        // JWT Mock 설정
        whenever(jwtUtil.generateAccessToken(any(), any(), any())).thenReturn("mock-token")
        whenever(jwtUtil.validateToken(any())).thenReturn(true)
        whenever(jwtUtil.getUserIdFromToken(any())).thenReturn(1L)
        whenever(jwtUtil.getRoleFromToken(any())).thenReturn("USER")
    }

    @Test
    @DisplayName("게시글 작성 → 조회 → 수정 → 삭제 통합 테스트")
    fun `complete post flow should work`() {
        // 1. 게시글 작성
        val createRequest = PostCreateRequest(
            title = "Test Post",
            content = "Test Content",
            categoryId = testCategory.id
        )

        val headers = HttpHeaders().apply {
            set("Authorization", "Bearer mock-token")
            contentType = MediaType.APPLICATION_JSON
        }

        val createResponse = restTemplate.postForEntity(
            "/api/posts",
            HttpEntity(createRequest, headers),
            Map::class.java
        )

        assertThat(createResponse.statusCode).isEqualTo(HttpStatus.CREATED)
        @Suppress("UNCHECKED_CAST")
        val createdPost = createResponse.body as Map<String, Any>
        val postId = (createdPost["id"] as Int).toLong()
        assertThat(createdPost["title"]).isEqualTo("Test Post")

        // 2. 게시글 조회
        val getResponse = restTemplate.getForEntity(
            "/api/posts/$postId",
            Map::class.java
        )

        assertThat(getResponse.statusCode).isEqualTo(HttpStatus.OK)
        @Suppress("UNCHECKED_CAST")
        val fetchedPost = getResponse.body as Map<String, Any>
        assertThat(fetchedPost["title"]).isEqualTo("Test Post")

        // 3. 게시글 수정
        val updateRequest = mapOf(
            "title" to "Updated Post",
            "content" to "Updated Content",
            "categoryId" to testCategory.id
        )

        val updateResponse = restTemplate.exchange(
            "/api/posts/$postId",
            HttpMethod.PUT,
            HttpEntity(updateRequest, headers),
            Map::class.java
        )

        assertThat(updateResponse.statusCode).isEqualTo(HttpStatus.OK)
        @Suppress("UNCHECKED_CAST")
        val updatedPost = updateResponse.body as Map<String, Any>
        assertThat(updatedPost["title"]).isEqualTo("Updated Post")

        // 4. 관리자로 삭제
        whenever(jwtUtil.getUserIdFromToken(any())).thenReturn(adminUser.id)
        whenever(jwtUtil.getRoleFromToken(any())).thenReturn("ADMIN")
        
        val adminHeaders = HttpHeaders().apply {
            set("Authorization", "Bearer mock-token")
        }

        val deleteResponse = restTemplate.exchange(
            "/api/posts/$postId",
            HttpMethod.DELETE,
            HttpEntity(null, adminHeaders),
            Void::class.java
        )

        assertThat(deleteResponse.statusCode).isEqualTo(HttpStatus.NO_CONTENT)
        assertThat(postRepository.findById(postId)).isEmpty
    }

    @Test
    @DisplayName("게시글 목록 페이징 테스트")
    fun `get posts with pagination should work`() {
        // given - 여러 게시글 생성
        for (i in 1..15) {
            postRepository.save(
                com.example.board.entity.Post(
                    title = "Post $i",
                    content = "Content $i",
                    author = testUser,
                    category = testCategory
                )
            )
        }

        // when
        val response = restTemplate.getForEntity(
            "/api/posts?page=0&size=10",
            Map::class.java
        )

        // then
        assertThat(response.statusCode).isEqualTo(HttpStatus.OK)
        @Suppress("UNCHECKED_CAST")
        val body = response.body as Map<String, Any>
        @Suppress("UNCHECKED_CAST")
        val content = body["content"] as List<Map<String, Any>>
        assertThat(content).hasSize(10)
        assertThat(body["totalElements"] as Int).isEqualTo(15)
        assertThat(body["totalPages"] as Int).isEqualTo(2)
    }

    @Test
    @DisplayName("카테고리별 게시글 필터링 테스트")
    fun `get posts by category should work`() {
        // given - 다른 카테고리 생성
        val otherCategory = categoryRepository.save(Category(name = "Other", description = "Other"))

        postRepository.save(
            com.example.board.entity.Post(
                title = "Post in TestCategory",
                content = "Content",
                author = testUser,
                category = testCategory
            )
        )

        postRepository.save(
            com.example.board.entity.Post(
                title = "Post in Other",
                content = "Content",
                author = testUser,
                category = otherCategory
            )
        )

        // when
        val response = restTemplate.getForEntity(
            "/api/posts?categoryId=${testCategory.id}",
            Map::class.java
        )

        // then
        assertThat(response.statusCode).isEqualTo(HttpStatus.OK)
        @Suppress("UNCHECKED_CAST")
        val body = response.body as Map<String, Any>
        @Suppress("UNCHECKED_CAST")
        val content = body["content"] as List<Map<String, Any>>
        assertThat(content).hasSize(1)
    }

    @Test
    @DisplayName("게시글 검색 테스트")
    fun `search posts should work`() {
        // given
        postRepository.save(
            com.example.board.entity.Post(
                title = "Spring Boot Guide",
                content = "Learn Spring Boot",
                author = testUser,
                category = testCategory
            )
        )

        postRepository.save(
            com.example.board.entity.Post(
                title = "Kotlin Tutorial",
                content = "Learn Kotlin",
                author = testUser,
                category = testCategory
            )
        )

        // when
        val response = restTemplate.getForEntity(
            "/api/posts?keyword=Spring",
            Map::class.java
        )

        // then
        assertThat(response.statusCode).isEqualTo(HttpStatus.OK)
        @Suppress("UNCHECKED_CAST")
        val body = response.body as Map<String, Any>
        @Suppress("UNCHECKED_CAST")
        val content = body["content"] as List<Map<String, Any>>
        assertThat(content).hasSize(1)
        assertThat(content[0]["title"]).isEqualTo("Spring Boot Guide")
    }

    @Test
    @DisplayName("인증 없이 게시글 작성 실패 테스트")
    fun `create post without auth should fail`() {
        val request = PostCreateRequest(
            title = "Test",
            content = "Content",
            categoryId = testCategory.id
        )

        val response = restTemplate.postForEntity(
            "/api/posts",
            request,
            Map::class.java
        )

        assertThat(response.statusCode).isEqualTo(HttpStatus.UNAUTHORIZED)
    }

    @Test
    @DisplayName("일반 사용자가 게시글 삭제 실패 테스트")
    fun `delete post as regular user should fail`() {
        // given
        val post = postRepository.save(
            com.example.board.entity.Post(
                title = "Test",
                content = "Content",
                author = testUser,
                category = testCategory
            )
        )

        val headers = HttpHeaders().apply {
            set("Authorization", "Bearer mock-token")
        }

        // when
        val response = restTemplate.exchange(
            "/api/posts/${post.id}",
            HttpMethod.DELETE,
            HttpEntity(null, headers),
            Void::class.java
        )

        // then
        assertThat(response.statusCode).isEqualTo(HttpStatus.FORBIDDEN)
    }
}
