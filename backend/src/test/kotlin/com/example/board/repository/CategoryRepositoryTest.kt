package com.example.board.repository

import com.example.board.entity.Category
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest
import org.springframework.test.context.ActiveProfiles

@DataJpaTest
@ActiveProfiles("test")
@DisplayName("CategoryRepository 테스트")
class CategoryRepositoryTest {

    @Autowired
    private lateinit var categoryRepository: CategoryRepository

    @Test
    @DisplayName("카테고리 저장 테스트")
    fun `save should persist category`() {
        // given
        val category = Category(name = "Technology", description = "Tech posts")

        // when
        val savedCategory = categoryRepository.save(category)

        // then
        assertThat(savedCategory.id).isNotNull()
        assertThat(savedCategory.name).isEqualTo("Technology")
        assertThat(savedCategory.description).isEqualTo("Tech posts")
    }

    @Test
    @DisplayName("카테고리 이름 중복 확인 테스트")
    fun `existsByName should check category name existence`() {
        // given
        val category = Category(name = "Technology", description = "Tech posts")
        categoryRepository.save(category)

        // when & then
        assertThat(categoryRepository.existsByName("Technology")).isTrue
        assertThat(categoryRepository.existsByName("Science")).isFalse
    }

    @Test
    @DisplayName("모든 카테고리 조회 테스트")
    fun `findAll should return all categories`() {
        // given
        categoryRepository.save(Category(name = "Tech", description = "Tech posts"))
        categoryRepository.save(Category(name = "Life", description = "Life posts"))
        categoryRepository.save(Category(name = "Food", description = "Food posts"))

        // when
        val categories = categoryRepository.findAll()

        // then
        assertThat(categories).hasSize(3)
    }

    @Test
    @DisplayName("카테고리 ID로 조회 테스트")
    fun `findById should return category`() {
        // given
        val category = Category(name = "Technology", description = "Tech posts")
        val savedCategory = categoryRepository.save(category)

        // when
        val foundCategory = categoryRepository.findById(savedCategory.id)

        // then
        assertThat(foundCategory).isPresent
        assertThat(foundCategory.get().name).isEqualTo("Technology")
    }

    @Test
    @DisplayName("카테고리 삭제 테스트")
    fun `delete should remove category`() {
        // given
        val category = Category(name = "Technology", description = "Tech posts")
        val savedCategory = categoryRepository.save(category)

        // when
        categoryRepository.deleteById(savedCategory.id)

        // then
        assertThat(categoryRepository.findById(savedCategory.id)).isEmpty
    }
}
