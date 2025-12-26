package com.vibe.space.user

import com.vibe.space.config.TestSecurityConfig
import com.vibe.space.user.api.UserRole
import com.vibe.space.user.api.dto.*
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
class UserControllerTest {

    @LocalServerPort
    private var port: Int = 0

    @Autowired
    private lateinit var restTemplate: TestRestTemplate

    private fun baseUrl() = "http://localhost:$port/api/users"

    @Test
    fun `사용자를 생성할 수 있다`() {
        // Given
        val request = CreateUserRequest(
            email = "test${System.currentTimeMillis()}@example.com",
            username = "testuser${System.currentTimeMillis()}",
            passwordHash = "hashed_password",
            fullName = "테스트 사용자",
            role = UserRole.CUSTOMER
        )

        // When
        val response = restTemplate.postForEntity(
            baseUrl(),
            request,
            UserResponse::class.java
        )

        // Then
        assertThat(response.statusCode).isEqualTo(HttpStatus.CREATED)
        assertThat(response.body).isNotNull
        assertThat(response.body?.username).isEqualTo(request.username)
    }

    @Test
    fun `사용자를 ID로 조회할 수 있다`() {
        // Given
        val createRequest = CreateUserRequest(
            email = "test${System.currentTimeMillis()}@example.com",
            username = "testuser${System.currentTimeMillis()}",
            passwordHash = "hashed_password",
            fullName = "테스트 사용자"
        )
        val created = restTemplate.postForEntity(
            baseUrl(),
            createRequest,
            UserResponse::class.java
        ).body!!

        // When
        val response = restTemplate.getForEntity(
            "${baseUrl()}/${created.id}",
            UserResponse::class.java
        )

        // Then
        assertThat(response.statusCode).isEqualTo(HttpStatus.OK)
        assertThat(response.body?.id).isEqualTo(created.id)
    }

    @Test
    fun `이메일로 사용자를 조회할 수 있다`() {
        // Given
        val email = "lookup${System.currentTimeMillis()}@example.com"
        val createRequest = CreateUserRequest(
            email = email,
            username = "testuser${System.currentTimeMillis()}",
            passwordHash = "hashed_password"
        )
        restTemplate.postForEntity(baseUrl(), createRequest, UserResponse::class.java)

        // When
        val response = restTemplate.getForEntity(
            "${baseUrl()}/email/$email",
            UserResponse::class.java
        )

        // Then
        assertThat(response.statusCode).isEqualTo(HttpStatus.OK)
        assertThat(response.body?.email).isEqualTo(email)
    }

    @Test
    fun `활성 사용자 목록을 조회할 수 있다`() {
        // When
        val response = restTemplate.getForEntity(
            "${baseUrl()}/active",
            Array<UserResponse>::class.java
        )

        // Then
        assertThat(response.statusCode).isEqualTo(HttpStatus.OK)
        assertThat(response.body).isNotNull
    }
}
