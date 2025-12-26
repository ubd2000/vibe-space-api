package com.vibe.space.order

import com.vibe.space.order.api.CartService
import com.vibe.space.order.internal.repository.CartItemRepository
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.test.context.ActiveProfiles
import org.springframework.transaction.annotation.Transactional

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class CartServiceTest {

    @Autowired
    private lateinit var cartService: CartService

    @Autowired
    private lateinit var cartItemRepository: CartItemRepository

    private val testUserId = 1L
    private val testProductId = 100L

    @BeforeEach
    fun setUp() {
        cartItemRepository.deleteAll()
    }

    @Test
    fun `장바구니에 상품을 추가할 수 있다`() {
        // when
        val cartItem = cartService.addToCart(testUserId, testProductId, 2)

        // then
        assertThat(cartItem.id).isNotNull
        assertThat(cartItem.userId).isEqualTo(testUserId)
        assertThat(cartItem.productId).isEqualTo(testProductId)
        assertThat(cartItem.quantity).isEqualTo(2)
    }

    @Test
    fun `이미 장바구니에 있는 상품을 추가하면 수량이 증가한다`() {
        // given
        cartService.addToCart(testUserId, testProductId, 1)

        // when
        val updatedCartItem = cartService.addToCart(testUserId, testProductId, 3)

        // then
        assertThat(updatedCartItem.quantity).isEqualTo(4)
        val cartItems = cartService.getCartItems(testUserId)
        assertThat(cartItems).hasSize(1)
    }

    @Test
    fun `장바구니 상품을 조회할 수 있다`() {
        // given
        cartService.addToCart(testUserId, testProductId, 1)

        // when
        val cartItem = cartService.getCartItem(testUserId, testProductId)

        // then
        assertThat(cartItem).isNotNull
        assertThat(cartItem?.productId).isEqualTo(testProductId)
    }

    @Test
    fun `사용자의 모든 장바구니 상품을 조회할 수 있다`() {
        // given
        cartService.addToCart(testUserId, 100L, 1)
        cartService.addToCart(testUserId, 101L, 2)
        cartService.addToCart(testUserId, 102L, 3)

        // when
        val cartItems = cartService.getCartItems(testUserId)

        // then
        assertThat(cartItems).hasSize(3)
    }

    @Test
    fun `장바구니 상품 수량을 업데이트할 수 있다`() {
        // given
        cartService.addToCart(testUserId, testProductId, 1)

        // when
        val updatedCartItem = cartService.updateCartItemQuantity(testUserId, testProductId, 5)

        // then
        assertThat(updatedCartItem).isNotNull
        assertThat(updatedCartItem?.quantity).isEqualTo(5)
    }

    @Test
    fun `수량을 0 이하로 업데이트하면 상품이 삭제된다`() {
        // given
        cartService.addToCart(testUserId, testProductId, 1)

        // when
        val result = cartService.updateCartItemQuantity(testUserId, testProductId, 0)

        // then
        assertThat(result).isNull()
        val cartItems = cartService.getCartItems(testUserId)
        assertThat(cartItems).isEmpty()
    }

    @Test
    fun `장바구니에서 상품을 제거할 수 있다`() {
        // given
        cartService.addToCart(testUserId, testProductId, 1)

        // when
        val result = cartService.removeFromCart(testUserId, testProductId)

        // then
        assertThat(result).isTrue
        val cartItem = cartService.getCartItem(testUserId, testProductId)
        assertThat(cartItem).isNull()
    }

    @Test
    fun `장바구니를 비울 수 있다`() {
        // given
        cartService.addToCart(testUserId, 100L, 1)
        cartService.addToCart(testUserId, 101L, 2)
        cartService.addToCart(testUserId, 102L, 3)

        // when
        cartService.clearCart(testUserId)

        // then
        val cartItems = cartService.getCartItems(testUserId)
        assertThat(cartItems).isEmpty()
    }

    @Test
    fun `상품이 장바구니에 있는지 확인할 수 있다`() {
        // given
        cartService.addToCart(testUserId, testProductId, 1)

        // when & then
        assertThat(cartService.isInCart(testUserId, testProductId)).isTrue
        assertThat(cartService.isInCart(testUserId, 999L)).isFalse
    }
}
