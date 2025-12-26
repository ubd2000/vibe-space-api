package com.vibe.space.order.api.dto

import com.vibe.space.order.internal.domain.CartItem

/**
 * Cart Request DTOs
 */
data class AddToCartRequest(
    val userId: Long,
    val productId: Long,
    val quantity: Int
)

data class UpdateCartItemRequest(
    val quantity: Int
)

/**
 * Cart Response DTOs
 */
data class CartItemResponse(
    val id: Long,
    val userId: Long,
    val productId: Long,
    val quantity: Int,
    val addedAt: String,
    val updatedAt: String
)

/**
 * Extension function for mapping
 */
fun CartItem.toResponse() = CartItemResponse(
    id = this.id!!,
    userId = this.userId,
    productId = this.productId,
    quantity = this.quantity,
    addedAt = this.addedAt.toString(),
    updatedAt = this.updatedAt.toString()
)
