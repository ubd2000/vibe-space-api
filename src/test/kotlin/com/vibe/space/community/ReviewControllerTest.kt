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
class ReviewControllerTest {

    @LocalServerPort
    private var port: Int = 0

    @Autowired
    private lateinit var restTemplate: TestRestTemplate

    private fun baseUrl() = "http://localhost:$port/api/reviews"

    @Test
    fun `리뷰를 생성할 수 있다`() {
        // Given
        val request = CreateReviewRequest(
            productId = 1L,
            userId = 1L,
            rating = 5,
            content = "정말 좋은 제품입니다!"
        )

        // When
        val response = restTemplate.postForEntity(
            baseUrl(),
            request,
            ReviewResponse::class.java
        )

        // Then
        assertThat(response.statusCode).isEqualTo(HttpStatus.CREATED)
        assertThat(response.body).isNotNull
        assertThat(response.body?.productId).isEqualTo(1L)
        assertThat(response.body?.rating).isEqualTo(5)
    }

    @Test
    fun `리뷰를 ID로 조회할 수 있다`() {
        // Given
        val createRequest = CreateReviewRequest(
            productId = 1L,
            userId = 1L,
            rating = 4,
            content = "좋습니다"
        )
        val created = restTemplate.postForEntity(
            baseUrl(),
            createRequest,
            ReviewResponse::class.java
        ).body!!

        // When
        val response = restTemplate.getForEntity(
            "${baseUrl()}/${created.id}",
            ReviewResponse::class.java
        )

        // Then
        assertThat(response.statusCode).isEqualTo(HttpStatus.OK)
        assertThat(response.body?.id).isEqualTo(created.id)
    }

    @Test
    fun `제품별 리뷰를 조회할 수 있다`() {
        // Given
        val productId = 1L

        // When
        val response = restTemplate.getForEntity(
            "${baseUrl()}/product/$productId",
            Array<ReviewResponse>::class.java
        )

        // Then
        assertThat(response.statusCode).isEqualTo(HttpStatus.OK)
        assertThat(response.body).isNotNull
    }

    @Test
    fun `도움됨 표시를 할 수 있다`() {
        // Given
        val createRequest = CreateReviewRequest(
            productId = 1L,
            userId = 1L,
            rating = 5,
            content = "테스트 리뷰"
        )
        val created = restTemplate.postForEntity(
            baseUrl(),
            createRequest,
            ReviewResponse::class.java
        ).body!!

        // When
        val response = restTemplate.postForEntity(
            "${baseUrl()}/${created.id}/helpful",
            null,
            ReviewResponse::class.java
        )

        // Then
        assertThat(response.statusCode).isEqualTo(HttpStatus.OK)
        assertThat(response.body?.helpfulCount).isGreaterThan(created.helpfulCount)
    }
}
