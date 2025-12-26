package com.vibe.space.creator

import com.vibe.space.config.TestSecurityConfig
import com.vibe.space.creator.api.dto.*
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
class CreatorControllerTest {

    @LocalServerPort
    private var port: Int = 0

    @Autowired
    private lateinit var restTemplate: TestRestTemplate

    private fun baseUrl() = "http://localhost:$port/api/creators"

    @Test
    fun `크리에이터를 생성할 수 있다`() {
        // Given
        val request = CreateCreatorRequest(
            userId = System.currentTimeMillis(),
            displayName = "테스트 크리에이터",
            description = "크리에이터 소개"
        )

        // When
        val response = restTemplate.postForEntity(
            baseUrl(),
            request,
            CreatorResponse::class.java
        )

        // Then
        assertThat(response.statusCode).isEqualTo(HttpStatus.CREATED)
        assertThat(response.body).isNotNull
        assertThat(response.body?.displayName).isEqualTo("테스트 크리에이터")
    }

    @Test
    fun `모든 크리에이터를 조회할 수 있다`() {
        // When
        val response = restTemplate.getForEntity(
            baseUrl(),
            Array<CreatorResponse>::class.java
        )

        // Then
        assertThat(response.statusCode).isEqualTo(HttpStatus.OK)
        assertThat(response.body).isNotNull
    }

    @Test
    fun `인증된 크리에이터만 조회할 수 있다`() {
        // When
        val response = restTemplate.getForEntity(
            "${baseUrl()}/verified",
            Array<CreatorResponse>::class.java
        )

        // Then
        assertThat(response.statusCode).isEqualTo(HttpStatus.OK)
        assertThat(response.body).isNotNull
    }

    @Test
    fun `크리에이터를 ID로 조회할 수 있다`() {
        // Given
        val createRequest = CreateCreatorRequest(
            userId = System.currentTimeMillis(),
            displayName = "조회 테스트"
        )
        val created = restTemplate.postForEntity(
            baseUrl(),
            createRequest,
            CreatorResponse::class.java
        ).body!!

        // When
        val response = restTemplate.getForEntity(
            "${baseUrl()}/${created.id}",
            CreatorResponse::class.java
        )

        // Then
        assertThat(response.statusCode).isEqualTo(HttpStatus.OK)
        assertThat(response.body?.id).isEqualTo(created.id)
    }

    @Test
    fun `팔로워 많은 순으로 조회할 수 있다`() {
        // When
        val response = restTemplate.getForEntity(
            "${baseUrl()}/top-followers",
            Array<CreatorResponse>::class.java
        )

        // Then
        assertThat(response.statusCode).isEqualTo(HttpStatus.OK)
        assertThat(response.body).isNotNull
    }

    @Test
    fun `평점 높은 순으로 조회할 수 있다`() {
        // When
        val response = restTemplate.getForEntity(
            "${baseUrl()}/top-rated",
            Array<CreatorResponse>::class.java
        )

        // Then
        assertThat(response.statusCode).isEqualTo(HttpStatus.OK)
        assertThat(response.body).isNotNull
    }
}
