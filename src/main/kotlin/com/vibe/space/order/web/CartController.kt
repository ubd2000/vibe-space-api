package com.vibe.space.order.web

import com.vibe.space.order.api.CartService
import com.vibe.space.order.api.dto.AddToCartRequest
import com.vibe.space.order.api.dto.CartItemResponse
import com.vibe.space.order.api.dto.UpdateCartItemRequest
import com.vibe.space.order.api.dto.toResponse
import io.swagger.v3.oas.annotations.tags.Tag
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@Tag(name = "Cart", description = "장바구니 API")
@RestController
@RequestMapping("/api/cart")
class CartController(
    private val cartService: CartService
) {

    /**
     * 장바구니에 상품 추가
     */
    @PostMapping("/items")
    fun addToCart(@RequestBody request: AddToCartRequest): ResponseEntity<CartItemResponse> {
        val cartItem = cartService.addToCart(
            userId = request.userId,
            productId = request.productId,
            quantity = request.quantity
        )
        return ResponseEntity.status(HttpStatus.CREATED).body(cartItem.toResponse())
    }

    /**
     * 사용자의 장바구니 조회
     */
    @GetMapping("/user/{userId}")
    fun getCartItems(@PathVariable userId: Long): ResponseEntity<List<CartItemResponse>> {
        val cartItems = cartService.getCartItems(userId)
        return ResponseEntity.ok(cartItems.map { it.toResponse() })
    }

    /**
     * 특정 장바구니 아이템 조회
     */
    @GetMapping("/user/{userId}/product/{productId}")
    fun getCartItem(
        @PathVariable userId: Long,
        @PathVariable productId: Long
    ): ResponseEntity<CartItemResponse> {
        val cartItem = cartService.getCartItem(userId, productId)
            ?: return ResponseEntity.notFound().build()
        return ResponseEntity.ok(cartItem.toResponse())
    }

    /**
     * 장바구니 아이템 수량 변경
     */
    @PatchMapping("/user/{userId}/product/{productId}")
    fun updateCartItemQuantity(
        @PathVariable userId: Long,
        @PathVariable productId: Long,
        @RequestBody request: UpdateCartItemRequest
    ): ResponseEntity<CartItemResponse> {
        val cartItem = cartService.updateCartItemQuantity(userId, productId, request.quantity)
            ?: return ResponseEntity.noContent().build()
        return ResponseEntity.ok(cartItem.toResponse())
    }

    /**
     * 장바구니에서 상품 제거
     */
    @DeleteMapping("/user/{userId}/product/{productId}")
    fun removeFromCart(
        @PathVariable userId: Long,
        @PathVariable productId: Long
    ): ResponseEntity<Void> {
        val removed = cartService.removeFromCart(userId, productId)
        return if (removed) {
            ResponseEntity.noContent().build()
        } else {
            ResponseEntity.notFound().build()
        }
    }

    /**
     * 장바구니 비우기
     */
    @DeleteMapping("/user/{userId}")
    fun clearCart(@PathVariable userId: Long): ResponseEntity<Void> {
        cartService.clearCart(userId)
        return ResponseEntity.noContent().build()
    }

    /**
     * 상품이 장바구니에 있는지 확인
     */
    @GetMapping("/user/{userId}/product/{productId}/exists")
    fun isInCart(
        @PathVariable userId: Long,
        @PathVariable productId: Long
    ): ResponseEntity<Map<String, Boolean>> {
        val exists = cartService.isInCart(userId, productId)
        return ResponseEntity.ok(mapOf("exists" to exists))
    }
}
