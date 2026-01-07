package com.vibe.space.catalog.api.dto

import com.vibe.space.catalog.internal.domain.WishlistItem

data class WishlistItemResponse(
    val id: Long,
    val userId: Long,
    val productId: Long,
    val addedAt: String
)

data class AddToWishlistRequest(
    val userId: Long,
    val productId: Long
)

internal fun WishlistItem.toResponse() = WishlistItemResponse(
    id = this.id!!,
    userId = this.userId,
    productId = this.productId,
    addedAt = this.addedAt.toString()
)
