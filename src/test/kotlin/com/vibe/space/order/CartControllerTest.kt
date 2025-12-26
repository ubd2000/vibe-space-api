package com.vibe.space.order

import com.vibe.space.config.TestSecurityConfig
import com.vibe.space.order.api.dto.*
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
class CartControllerTest {

    @LocalServerPort
    private var port: Int = 0

    @Autowired
    private lateinit var restTemplate: TestRestTemplate

    private fun baseUrl() = "http://localhost:$port/api/cart"

    @Test
    fun `장바구니에 상품을 추가할 수 있다`() {
        // Given
        val request = AddToCartRequest(
            userId = 1L,
            productId = 1L,
            quantity = 2
        )

        // When
        val response = restTemplate.postForEntity(
            "${baseUrl()}/items",
            request,
            CartItemResponse::class.java
        )

        // Then
        assertThat(response.statusCode).isEqualTo(HttpStatus.CREATED)
        assertThat(response.body).isNotNull
        assertThat(response.body?.userId).isEqualTo(1L)
        assertThat(response.body?.productId).isEqualTo(1L)
    }

    @Test
    fun `사용자의 장바구니를 조회할 수 있다`() {
        // Given
        val userId = 1L
        val addRequest = AddToCartRequest(userId, 1L, 1)
        restTemplate.postForEntity("${baseUrl()}/items", addRequest, CartItemResponse::class.java)

        // When
        val response = restTemplate.getForEntity(
            "${baseUrl()}/user/$userId",
            Array<CartItemResponse>::class.java
        )

        // Then
        assertThat(response.statusCode).isEqualTo(HttpStatus.OK)
        assertThat(response.body).isNotNull
    }

    @Test
    fun `특정 장바구니 아이템을 조회할 수 있다`() {
        // Given
        val userId = 1L
        val productId = 1L
        val addRequest = AddToCartRequest(userId, productId, 1)
        restTemplate.postForEntity("${baseUrl()}/items", addRequest, CartItemResponse::class.java)

        // When
        val response = restTemplate.getForEntity(
            "${baseUrl()}/user/$userId/product/$productId",
            CartItemResponse::class.java
        )

        // Then
        assertThat(response.statusCode).isEqualTo(HttpStatus.OK)
        assertThat(response.body?.userId).isEqualTo(userId)
        assertThat(response.body?.productId).isEqualTo(productId)
    }

    @Test
    fun `상품이 장바구니에 있는지 확인할 수 있다`() {
        // Given
        val userId = 1L
        val productId = 1L
        val addRequest = AddToCartRequest(userId, productId, 1)
        restTemplate.postForEntity("${baseUrl()}/items", addRequest, CartItemResponse::class.java)

        // When
        val response = restTemplate.getForEntity(
            "${baseUrl()}/user/$userId/product/$productId/exists",
            Map::class.java
        )

        // Then
        assertThat(response.statusCode).isEqualTo(HttpStatus.OK)
        assertThat(response.body?.get("exists")).isEqualTo(true)
    }
}
