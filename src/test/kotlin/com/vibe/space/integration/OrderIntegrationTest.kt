package com.vibe.space.integration

import com.vibe.space.catalog.api.ProductService
import com.vibe.space.order.api.CartService
import com.vibe.space.order.api.OrderService
import com.vibe.space.order.api.OrderStatus
import com.vibe.space.order.api.dto.OrderItemData
import com.vibe.space.user.api.UserRole
import com.vibe.space.user.api.UserService
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.test.context.ActiveProfiles
import org.springframework.transaction.annotation.Transactional
import java.math.BigDecimal

/**
 * 주문 프로세스 통합 테스트
 * User, Product, Cart, Order 모듈이 함께 동작하는 시나리오를 테스트합니다.
 */
@SpringBootTest
@ActiveProfiles("test")
@Transactional
class OrderIntegrationTest {

    @Autowired
    private lateinit var userService: UserService

    @Autowired
    private lateinit var productService: ProductService

    @Autowired
    private lateinit var cartService: CartService

    @Autowired
    private lateinit var orderService: OrderService

    private var userId: Long = 0
    private var productId1: Long = 0
    private var productId2: Long = 0

    @BeforeEach
    fun setUp() {
        // 테스트 사용자 생성
        val user = userService.createUser(
            email = "customer@example.com",
            username = "customer",
            passwordHash = "hashedPassword",
            role = UserRole.CUSTOMER
        )
        userId = user.id!!

        // 테스트 제품 생성
        val product1 = productService.createProduct(
            name = "Product 1",
            description = "Test Product 1",
            price = BigDecimal("29.99"),
            stock = 100
        )
        productId1 = product1.id!!

        val product2 = productService.createProduct(
            name = "Product 2",
            description = "Test Product 2",
            price = BigDecimal("49.99"),
            stock = 50
        )
        productId2 = product2.id!!
    }

    @Test
    fun `전체 주문 프로세스를 진행할 수 있다`() {
        // 1. 장바구니에 상품 추가
        cartService.addToCart(userId, productId1, 2)
        cartService.addToCart(userId, productId2, 1)

        // 장바구니 확인
        val cartItems = cartService.getCartItems(userId)
        assertThat(cartItems).hasSize(2)

        // 2. 주문 생성
        val product1 = productService.getProductById(productId1)!!
        val product2 = productService.getProductById(productId2)!!

        val orderItems = listOf(
            OrderItemData(productId1, product1.name, product1.price, 2, null),
            OrderItemData(productId2, product2.name, product2.price, 1, null)
        )

        val subtotal = product1.price.multiply(BigDecimal("2"))
            .add(product2.price.multiply(BigDecimal("1")))

        val order = orderService.createOrder(userId, orderItems, subtotal)

        // 주문 검증
        assertThat(order.id).isNotNull
        assertThat(order.userId).isEqualTo(userId)
        assertThat(order.items).hasSize(2)
        assertThat(order.status).isEqualTo(OrderStatus.PENDING)
        assertThat(order.total).isEqualByComparingTo(subtotal)

        // 3. 주문 결제
        val paidOrder = orderService.updateOrderStatus(order.id!!, OrderStatus.PAID)
        assertThat(paidOrder?.status).isEqualTo(OrderStatus.PAID)

        // 4. 주문 완료
        val completedOrder = orderService.updateOrderStatus(order.id!!, OrderStatus.COMPLETED)
        assertThat(completedOrder?.status).isEqualTo(OrderStatus.COMPLETED)
        assertThat(completedOrder?.completedAt).isNotNull()
    }

    @Test
    fun `주문을 취소할 수 있다`() {
        // 1. 주문 생성
        val product = productService.getProductById(productId1)!!
        val orderItems = listOf(
            OrderItemData(productId1, product.name, product.price, 1, null)
        )

        val order = orderService.createOrder(userId, orderItems, product.price)
        assertThat(order.status).isEqualTo(OrderStatus.PENDING)

        // 2. 주문 취소
        val cancelledOrder = orderService.updateOrderStatus(order.id!!, OrderStatus.CANCELLED)

        // 취소 확인
        assertThat(cancelledOrder?.status).isEqualTo(OrderStatus.CANCELLED)
    }

    @Test
    fun `사용자의 모든 주문을 조회할 수 있다`() {
        // 여러 주문 생성
        val product1 = productService.getProductById(productId1)!!
        val product2 = productService.getProductById(productId2)!!

        orderService.createOrder(
            userId,
            listOf(OrderItemData(productId1, product1.name, product1.price, 1, null)),
            product1.price
        )

        orderService.createOrder(
            userId,
            listOf(OrderItemData(productId2, product2.name, product2.price, 2, null)),
            product2.price.multiply(BigDecimal("2"))
        )

        // 사용자의 모든 주문 조회
        val orders = orderService.getOrdersByUserId(userId)
        assertThat(orders).hasSize(2)
    }
}
