package com.vibe.space.catalog

import com.vibe.space.catalog.api.dto.*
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
import java.math.BigDecimal

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
@Import(TestSecurityConfig::class)
class ProductControllerTest {

    @LocalServerPort
    private var port: Int = 0

    @Autowired
    private lateinit var restTemplate: TestRestTemplate

    private fun baseUrl() = "http://localhost:$port/api/products"

    @Test
    fun `제품을 생성할 수 있다`() {
        // Given
        val request = CreateProductRequest(
            name = "테스트 제품",
            description = "제품 설명",
            price = BigDecimal("29.99"),
            stock = 100
        )

        // When
        val response = restTemplate.postForEntity(
            baseUrl(),
            request,
            ProductResponse::class.java
        )

        // Then
        assertThat(response.statusCode).isEqualTo(HttpStatus.CREATED)
        assertThat(response.body).isNotNull
        assertThat(response.body?.name).isEqualTo("테스트 제품")
    }

    @Test
    fun `모든 제품을 조회할 수 있다`() {
        // When
        val response = restTemplate.getForEntity(
            baseUrl(),
            Array<ProductResponse>::class.java
        )

        // Then
        assertThat(response.statusCode).isEqualTo(HttpStatus.OK)
        assertThat(response.body).isNotNull
    }

    @Test
    fun `활성 제품만 조회할 수 있다`() {
        // When
        val response = restTemplate.getForEntity(
            "${baseUrl()}/active",
            Array<ProductResponse>::class.java
        )

        // Then
        assertThat(response.statusCode).isEqualTo(HttpStatus.OK)
        assertThat(response.body).isNotNull
    }

    @Test
    fun `제품을 ID로 조회할 수 있다`() {
        // Given
        val createRequest = CreateProductRequest(
            name = "조회 테스트 제품",
            description = "설명",
            price = BigDecimal("19.99"),
            stock = 50
        )
        val created = restTemplate.postForEntity(
            baseUrl(),
            createRequest,
            ProductResponse::class.java
        ).body!!

        // When
        val response = restTemplate.getForEntity(
            "${baseUrl()}/${created.id}",
            ProductResponse::class.java
        )

        // Then
        assertThat(response.statusCode).isEqualTo(HttpStatus.OK)
        assertThat(response.body?.id).isEqualTo(created.id)
    }
}
