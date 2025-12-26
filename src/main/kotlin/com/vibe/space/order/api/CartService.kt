package com.vibe.space.order.api

import com.vibe.space.order.internal.domain.CartItem

interface CartService {

    fun getCartItems(userId: Long): List<CartItem>

    fun getCartItem(userId: Long, productId: Long): CartItem?

    fun addToCart(userId: Long, productId: Long, quantity: Int = 1): CartItem

    fun updateCartItemQuantity(userId: Long, productId: Long, quantity: Int): CartItem?

    fun removeFromCart(userId: Long, productId: Long): Boolean

    fun clearCart(userId: Long)

    fun isInCart(userId: Long, productId: Long): Boolean
}
