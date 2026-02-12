package com.example.board.repository

import com.example.board.entity.Category
import com.example.board.entity.Post
import com.example.board.entity.Role
import com.example.board.entity.User
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager
import org.springframework.data.domain.PageRequest
import org.springframework.test.context.ActiveProfiles

@DataJpaTest
@ActiveProfiles("test")
@DisplayName("PostRepository 테스트")
class PostRepositoryTest {

    @Autowired
    private lateinit var postRepository: PostRepository

    @Autowired
    private lateinit var userRepository: UserRepository

    @Autowired
    private lateinit var categoryRepository: CategoryRepository

    @Autowired
    private lateinit var entityManager: TestEntityManager

    private lateinit var testUser: User
    private lateinit var testCategory: Category

    @BeforeEach
    fun setUp() {
        // Create test user
        testUser = User(
            email = "test@example.com",
            password = "password123",
            username = "TestUser",
            role = Role.USER
        )
        userRepository.save(testUser)

        // Create test category
        testCategory = Category(name = "TestCategory", description = "Test Description")
        categoryRepository.save(testCategory)

        entityManager.flush()
    }

    @Test
    @DisplayName("게시글 저장 테스트")
    fun `save should persist post`() {
        // given
        val post = Post(
            title = "Test Title",
            content = "Test Content",
            author = testUser,
            category = testCategory
        )

        // when
        val savedPost = postRepository.save(post)

        // then
        assertThat(savedPost.id).isNotNull()
        assertThat(savedPost.title).isEqualTo("Test Title")
        assertThat(savedPost.author.email).isEqualTo("test@example.com")
        assertThat(savedPost.category.name).isEqualTo("TestCategory")
    }

    @Test
    @DisplayName("게시글 페이징 조회 테스트")
    fun `findAllWithAuthorAndCategory should return paginated posts`() {
        // given
        for (i in 1..15) {
            val post = Post(
                title = "Title $i",
                content = "Content $i",
                author = testUser,
                category = testCategory
            )
            postRepository.save(post)
        }
        entityManager.flush()

        // when
        val pageable = PageRequest.of(0, 10)
        val posts = postRepository.findAllWithAuthorAndCategory(pageable)

        // then
        assertThat(posts.content).hasSize(10)
        assertThat(posts.totalElements).isEqualTo(15)
        assertThat(posts.totalPages).isEqualTo(2)
    }

    @Test
    @DisplayName("카테고리별 게시글 조회 테스트")
    fun `findByCategoryId should return posts in category`() {
        // given
        val category2 = Category(name = "Category2", description = "Desc")
        categoryRepository.save(category2)

        val post1 = Post(title = "Post1", content = "Content1", author = testUser, category = testCategory)
        val post2 = Post(title = "Post2", content = "Content2", author = testUser, category = category2)
        val post3 = Post(title = "Post3", content = "Content3", author = testUser, category = testCategory)
        postRepository.saveAll(listOf(post1, post2, post3))
        entityManager.flush()

        // when
        val posts = postRepository.findByCategoryId(testCategory.id, PageRequest.of(0, 10))

        // then
        assertThat(posts.content).hasSize(2)
        assertThat(posts.content.map { it.title }).contains("Post1", "Post3")
    }

    @Test
    @DisplayName("키워드 검색 테스트")
    fun `searchByKeyword should return matching posts`() {
        // given
        val post1 = Post(title = "Spring Boot Guide", content = "Content1", author = testUser, category = testCategory)
        val post2 = Post(title = "Kotlin Tutorial", content = "Spring Framework", author = testUser, category = testCategory)
        val post3 = Post(title = "Other Post", content = "Other Content", author = testUser, category = testCategory)
        postRepository.saveAll(listOf(post1, post2, post3))
        entityManager.flush()

        // when
        val posts = postRepository.searchByKeyword("Spring", PageRequest.of(0, 10))

        // then
        assertThat(posts.content).hasSize(2)
    }

    @Test
    @DisplayName("조회수 증가 테스트")
    fun `increaseViewCount should increment view count`() {
        // given
        val post = Post(title = "Test", content = "Content", author = testUser, category = testCategory, viewCount = 0)
        val savedPost = postRepository.save(post)
        entityManager.flush()

        // when
        postRepository.increaseViewCount(savedPost.id)
        entityManager.flush()
        entityManager.clear()

        // then
        val updatedPost = postRepository.findById(savedPost.id).get()
        assertThat(updatedPost.viewCount).isEqualTo(1)
    }

    @Test
    @DisplayName("카테고리별 게시글 수 조회 테스트")
    fun `countByCategoryId should return count`() {
        // given
        val post1 = Post(title = "Post1", content = "Content1", author = testUser, category = testCategory)
        val post2 = Post(title = "Post2", content = "Content2", author = testUser, category = testCategory)
        postRepository.saveAll(listOf(post1, post2))

        // when & then
        assertThat(postRepository.countByCategoryId(testCategory.id)).isEqualTo(2)
    }

    @Test
    @DisplayName("작성자별 게시글 수 조회 테스트")
    fun `countByAuthorId should return count`() {
        // given
        val post1 = Post(title = "Post1", content = "Content1", author = testUser, category = testCategory)
        val post2 = Post(title = "Post2", content = "Content2", author = testUser, category = testCategory)
        postRepository.saveAll(listOf(post1, post2))

        // when & then
        assertThat(postRepository.countByAuthorId(testUser.id)).isEqualTo(2)
    }
}
