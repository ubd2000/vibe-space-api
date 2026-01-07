package com.vibe.space.catalog.internal.repository

import com.vibe.space.catalog.internal.domain.WishlistItem
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

@Repository
internal interface WishlistRepository : JpaRepository<WishlistItem, Long> {
    fun findByUserId(userId: Long): List<WishlistItem>
    fun findByUserIdAndProductId(userId: Long, productId: Long): WishlistItem?
    fun deleteByUserIdAndProductId(userId: Long, productId: Long)
    fun existsByUserIdAndProductId(userId: Long, productId: Long): Boolean
}
