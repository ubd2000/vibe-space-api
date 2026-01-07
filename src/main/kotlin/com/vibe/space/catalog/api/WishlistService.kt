package com.vibe.space.catalog.api

import com.vibe.space.catalog.api.dto.WishlistItemResponse

interface WishlistService {
    fun addToWishlist(userId: Long, productId: Long): WishlistItemResponse
    fun removeFromWishlist(userId: Long, productId: Long): Boolean
    fun getUserWishlist(userId: Long): List<WishlistItemResponse>
    fun isInWishlist(userId: Long, productId: Long): Boolean
}
