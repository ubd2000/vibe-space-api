package com.vibe.space.order.internal.repository

import com.vibe.space.order.internal.domain.CartItem
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

@Repository
interface CartItemRepository : JpaRepository<CartItem, Long> {

    fun findByUserId(userId: Long): List<CartItem>

    fun findByUserIdAndProductId(userId: Long, productId: Long): CartItem?

    fun deleteByUserId(userId: Long)

    fun deleteByUserIdAndProductId(userId: Long, productId: Long)

    fun existsByUserIdAndProductId(userId: Long, productId: Long): Boolean
}
