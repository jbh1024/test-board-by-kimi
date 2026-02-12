package com.example.board.service

import com.example.board.dto.PostCreateRequest
import com.example.board.dto.PostUpdateRequest
import com.example.board.entity.Category
import com.example.board.entity.Post
import com.example.board.entity.Role
import com.example.board.entity.User
import com.example.board.exception.ForbiddenException
import com.example.board.exception.ResourceNotFoundException
import com.example.board.repository.AttachmentRepository
import com.example.board.repository.CommentRepository
import com.example.board.repository.PostRepository
import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.InjectMocks
import org.mockito.Mock
import org.mockito.junit.jupiter.MockitoExtension
import org.mockito.kotlin.any
import org.mockito.kotlin.whenever
import org.springframework.data.domain.PageImpl
import org.springframework.data.domain.PageRequest
import java.util.Optional

@ExtendWith(MockitoExtension::class)
@DisplayName("PostService 단위 테스트")
class PostServiceTest {

    @Mock
    private lateinit var postRepository: PostRepository

    @Mock
    private lateinit var commentRepository: CommentRepository

    @Mock
    private lateinit var attachmentRepository: AttachmentRepository

    @Mock
    private lateinit var categoryService: CategoryService

    @Mock
    private lateinit var fileService: FileService

    @InjectMocks
    private lateinit var postService: PostService

    private lateinit var testUser: User
    private lateinit var adminUser: User
    private lateinit var testCategory: Category
    private lateinit var testPost: Post

    @BeforeEach
    fun setUp() {
        testUser = User(id = 1L, email = "user@example.com", password = "pass", username = "User", role = Role.USER)
        adminUser = User(id = 2L, email = "admin@example.com", password = "pass", username = "Admin", role = Role.ADMIN)
        testCategory = Category(id = 1L, name = "TestCategory", description = "Desc")
        testPost = Post(
            id = 1L,
            title = "Test Title",
            content = "Test Content",
            author = testUser,
            category = testCategory,
            viewCount = 0
        )
    }

    @Test
    @DisplayName("게시글 생성 성공 테스트")
    fun `createPost should create new post`() {
        // given
        val request = PostCreateRequest(title = "New Title", content = "New Content", categoryId = 1L)

        whenever(categoryService.getCategoryEntityById(1L)).thenReturn(testCategory)
        whenever(postRepository.save(any<Post>())).thenReturn(
            testPost.copy(title = request.title, content = request.content)
        )

        // when
        val result = postService.createPost(request, testUser)

        // then
        assertThat(result.title).isEqualTo(request.title)
        assertThat(result.content).isEqualTo(request.content)
        assertThat(result.author.username).isEqualTo(testUser.username)
        org.mockito.kotlin.verify(postRepository).save(any<Post>())
    }

    @Test
    @DisplayName("게시글 수정 - 작성자 성공 테스트")
    fun `updatePost should update when user is author`() {
        // given
        val request = PostUpdateRequest(title = "Updated Title", content = "Updated Content", categoryId = 1L)

        whenever(postRepository.findByIdWithAuthorAndCategory(1L)).thenReturn(testPost)
        whenever(categoryService.getCategoryEntityById(1L)).thenReturn(testCategory)
        whenever(postRepository.save(any<Post>())).thenReturn(testPost)
        whenever(commentRepository.countByPostId(1L)).thenReturn(0L)

        // when
        val result = postService.updatePost(1L, request, testUser)

        // then
        assertThat(result.title).isEqualTo(request.title)
    }

    @Test
    @DisplayName("게시글 수정 - 다른 사용자 실패 테스트")
    fun `updatePost should throw ForbiddenException when user is not author or admin`() {
        // given
        val otherUser = User(id = 3L, email = "other@example.com", password = "pass", username = "Other", role = Role.USER)
        val request = PostUpdateRequest(title = "Updated", content = "Updated", categoryId = 1L)

        whenever(postRepository.findByIdWithAuthorAndCategory(1L)).thenReturn(testPost)

        // when & then
        assertThatThrownBy { postService.updatePost(1L, request, otherUser) }
            .isInstanceOf(ForbiddenException::class.java)
            .hasMessageContaining("permission")
    }

    @Test
    @DisplayName("게시글 삭제 - ADMIN 성공 테스트")
    fun `deletePost should delete when user is admin`() {
        // given
        whenever(postRepository.findById(1L)).thenReturn(Optional.of(testPost))
        org.mockito.kotlin.doNothing().whenever(fileService).deleteAttachmentsByPostId(1L)
        org.mockito.kotlin.doNothing().whenever(postRepository).delete(testPost)

        // when
        postService.deletePost(1L, adminUser, fileService)

        // then
        org.mockito.kotlin.verify(fileService).deleteAttachmentsByPostId(1L)
        org.mockito.kotlin.verify(postRepository).delete(testPost)
    }

    @Test
    @DisplayName("게시글 삭제 - 일반 사용자 실패 테스트")
    fun `deletePost should throw ForbiddenException when user is not admin`() {
        // given
        whenever(postRepository.findById(1L)).thenReturn(Optional.of(testPost))

        // when & then
        assertThatThrownBy { postService.deletePost(1L, testUser, fileService) }
            .isInstanceOf(ForbiddenException::class.java)
            .hasMessageContaining("Only administrators")
    }

    @Test
    @DisplayName("존재하지 않는 게시글 조회 실패 테스트")
    fun `getPostById should throw ResourceNotFoundException when post not exists`() {
        // given
        whenever(postRepository.findByIdWithAuthorAndCategory(999L)).thenReturn(null)

        // when & then
        assertThatThrownBy { postService.getPostById(999L) }
            .isInstanceOf(ResourceNotFoundException::class.java)
            .hasMessageContaining("Post not found")
    }

    @Test
    @DisplayName("모든 게시글 페이징 조회 테스트")
    fun `getAllPosts should return paginated posts`() {
        // given
        val posts = listOf(testPost, testPost.copy(id = 2L, title = "Title 2"))
        val pageable = PageRequest.of(0, 10)
        val page = PageImpl(posts, pageable, 2)

        whenever(postRepository.findAllWithAuthorAndCategory(any<PageRequest>())).thenReturn(page)
        whenever(commentRepository.countByPostId(1L)).thenReturn(0L)
        whenever(commentRepository.countByPostId(2L)).thenReturn(0L)

        // when
        val result = postService.getAllPosts(0, 10)

        // then
        assertThat(result.content).hasSize(2)
        assertThat(result.totalElements).isEqualTo(2)
    }

    @Test
    @DisplayName("조회수 증가 테스트")
    fun `increaseViewCount should increment count`() {
        // when
        postService.increaseViewCount(1L)

        // then
        org.mockito.kotlin.verify(postRepository).increaseViewCount(1L)
    }
}
