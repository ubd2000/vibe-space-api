package com.vibe.space.order.internal.service

import com.vibe.space.order.api.CartService
import com.vibe.space.order.api.events.CartItemAddedEvent
import com.vibe.space.order.internal.domain.CartItem
import com.vibe.space.order.internal.repository.CartItemRepository
import org.springframework.context.ApplicationEventPublisher
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
@Transactional(readOnly = true)
internal class CartServiceImpl(
    private val cartItemRepository: CartItemRepository,
    private val events: ApplicationEventPublisher
) : CartService {

    override fun getCartItems(userId: Long): List<CartItem> {
        return cartItemRepository.findByUserId(userId)
    }

    override fun getCartItem(userId: Long, productId: Long): CartItem? {
        return cartItemRepository.findByUserIdAndProductId(userId, productId)
    }

    @Transactional
    override fun addToCart(userId: Long, productId: Long, quantity: Int): CartItem {
        // Check if item already exists in cart
        val existingItem = cartItemRepository.findByUserIdAndProductId(userId, productId)

        val cartItem = if (existingItem != null) {
            // Update quantity
            existingItem.quantity += quantity
            cartItemRepository.save(existingItem)
        } else {
            // Create new cart item
            val newItem = CartItem(
                userId = userId,
                productId = productId,
                quantity = quantity
            )
            cartItemRepository.save(newItem)
        }

        // 장바구니 추가 이벤트 발행
        events.publishEvent(
            CartItemAddedEvent(
                userId = userId,
                productId = productId,
                quantity = quantity
            )
        )

        return cartItem
    }

    @Transactional
    override fun updateCartItemQuantity(userId: Long, productId: Long, quantity: Int): CartItem? {
        val cartItem = cartItemRepository.findByUserIdAndProductId(userId, productId) ?: return null

        if (quantity <= 0) {
            cartItemRepository.delete(cartItem)
            return null
        }

        cartItem.quantity = quantity
        return cartItemRepository.save(cartItem)
    }

    @Transactional
    override fun removeFromCart(userId: Long, productId: Long): Boolean {
        val cartItem = cartItemRepository.findByUserIdAndProductId(userId, productId) ?: return false
        cartItemRepository.delete(cartItem)
        return true
    }

    @Transactional
    override fun clearCart(userId: Long) {
        cartItemRepository.deleteByUserId(userId)
    }

    override fun isInCart(userId: Long, productId: Long): Boolean {
        return cartItemRepository.existsByUserIdAndProductId(userId, productId)
    }
}
