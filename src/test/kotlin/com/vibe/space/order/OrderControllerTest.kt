package com.vibe.space.order

import com.vibe.space.config.TestSecurityConfig
import com.vibe.space.order.api.OrderStatus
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
import java.math.BigDecimal

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
@Import(TestSecurityConfig::class)
class OrderControllerTest {

    @LocalServerPort
    private var port: Int = 0

    @Autowired
    private lateinit var restTemplate: TestRestTemplate

    private fun baseUrl() = "http://localhost:$port/api/orders"

    @Test
    fun `주문을 생성할 수 있다`() {
        // Given
        val items = listOf(
            OrderItemData(
                productId = 1L,
                productName = "테스트 제품",
                unitPrice = BigDecimal("29.99"),
                quantity = 2
            )
        )
        val request = CreateOrderRequest(
            userId = 1L,
            items = items,
            subtotal = BigDecimal("59.98"),
            tax = BigDecimal("5.99")
        )

        // When
        val response = restTemplate.postForEntity(
            baseUrl(),
            request,
            OrderResponse::class.java
        )

        // Then
        assertThat(response.statusCode).isEqualTo(HttpStatus.CREATED)
        assertThat(response.body).isNotNull
        assertThat(response.body?.userId).isEqualTo(1L)
        assertThat(response.body?.status).isEqualTo(OrderStatus.PENDING)
    }

    @Test
    fun `주문을 ID로 조회할 수 있다`() {
        // Given
        val items = listOf(
            OrderItemData(
                productId = 1L,
                productName = "제품",
                unitPrice = BigDecimal("10.00"),
                quantity = 1
            )
        )
        val createRequest = CreateOrderRequest(
            userId = 1L,
            items = items,
            subtotal = BigDecimal("10.00")
        )
        val created = restTemplate.postForEntity(
            baseUrl(),
            createRequest,
            OrderResponse::class.java
        ).body!!

        // When
        val response = restTemplate.getForEntity(
            "${baseUrl()}/${created.id}",
            OrderResponse::class.java
        )

        // Then
        assertThat(response.statusCode).isEqualTo(HttpStatus.OK)
        assertThat(response.body?.id).isEqualTo(created.id)
    }

    @Test
    fun `사용자의 주문 목록을 조회할 수 있다`() {
        // Given
        val userId = 1L

        // When
        val response = restTemplate.getForEntity(
            "${baseUrl()}/user/$userId",
            Array<OrderResponse>::class.java
        )

        // Then
        assertThat(response.statusCode).isEqualTo(HttpStatus.OK)
        assertThat(response.body).isNotNull
    }

    @Test
    fun `상태별 주문을 조회할 수 있다`() {
        // Given
        val status = OrderStatus.PENDING

        // When
        val response = restTemplate.getForEntity(
            "${baseUrl()}/status/$status",
            Array<OrderResponse>::class.java
        )

        // Then
        assertThat(response.statusCode).isEqualTo(HttpStatus.OK)
        assertThat(response.body).isNotNull
    }
}
