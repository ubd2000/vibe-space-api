package com.vibe.space.community

import com.vibe.space.community.api.dto.*
import com.vibe.space.config.TestSecurityConfig
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.test.web.client.TestRestTemplate
import org.springframework.boot.test.web.server.LocalServerPort
import org.springframework.context.annotation.Import
import org.springframework.http.HttpStatus
import org.springframework.test.context.ActiveProfiles
import org.assertj.core.api.Assertions.assertThat

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
@Import(TestSecurityConfig::class)
class PostControllerTest {

    @LocalServerPort
    private var port: Int = 0

    @Autowired
    private lateinit var restTemplate: TestRestTemplate

    private fun baseUrl() = "http://localhost:$port/api/posts"

    @Test
    fun `게시글을 생성할 수 있다`() {
        // Given
        val request = CreatePostRequest(
            authorId = 1L,
            title = "테스트 게시글",
            content = "게시글 내용입니다",
            category = "GENERAL"
        )

        // When
        val response = restTemplate.postForEntity(
            baseUrl(),
            request,
            PostResponse::class.java
        )

        // Then
        assertThat(response.statusCode).isEqualTo(HttpStatus.CREATED)
        assertThat(response.body).isNotNull
        assertThat(response.body?.title).isEqualTo("테스트 게시글")
    }

    @Test
    fun `게시글을 ID로 조회할 수 있다`() {
        // Given
        val createRequest = CreatePostRequest(
            authorId = 1L,
            title = "조회 테스트",
            content = "내용",
            category = "GENERAL"
        )
        val created = restTemplate.postForEntity(
            baseUrl(),
            createRequest,
            PostResponse::class.java
        ).body!!

        // When
        val response = restTemplate.getForEntity(
            "${baseUrl()}/${created.id}",
            PostResponse::class.java
        )

        // Then
        assertThat(response.statusCode).isEqualTo(HttpStatus.OK)
        assertThat(response.body?.id).isEqualTo(created.id)
    }

    @Test
    fun `활성 게시글 목록을 조회할 수 있다`() {
        // When
        val response = restTemplate.getForEntity(
            baseUrl(),
            Array<PostResponse>::class.java
        )

        // Then
        assertThat(response.statusCode).isEqualTo(HttpStatus.OK)
        assertThat(response.body).isNotNull
    }

    @Test
    fun `게시글 좋아요를 증가시킬 수 있다`() {
        // Given
        val createRequest = CreatePostRequest(
            authorId = 1L,
            title = "좋아요 테스트",
            content = "내용",
            category = "GENERAL"
        )
        val created = restTemplate.postForEntity(
            baseUrl(),
            createRequest,
            PostResponse::class.java
        ).body!!

        // When
        val response = restTemplate.postForEntity(
            "${baseUrl()}/${created.id}/like",
            null,
            PostResponse::class.java
        )

        // Then
        assertThat(response.statusCode).isEqualTo(HttpStatus.OK)
        assertThat(response.body?.likes).isGreaterThan(created.likes)
    }

    @Test
    fun `게시글 조회수를 증가시킬 수 있다`() {
        // Given
        val createRequest = CreatePostRequest(
            authorId = 1L,
            title = "조회수 테스트",
            content = "내용",
            category = "GENERAL"
        )
        val created = restTemplate.postForEntity(
            baseUrl(),
            createRequest,
            PostResponse::class.java
        ).body!!

        // When
        val response = restTemplate.postForEntity(
            "${baseUrl()}/${created.id}/view",
            null,
            Void::class.java
        )

        // Then
        assertThat(response.statusCode).isEqualTo(HttpStatus.OK)
    }
}
