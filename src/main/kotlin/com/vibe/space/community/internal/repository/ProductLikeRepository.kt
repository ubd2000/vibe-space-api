package com.vibe.space.community.internal.repository

import com.vibe.space.community.internal.domain.ProductLike
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

@Repository
interface ProductLikeRepository : JpaRepository<ProductLike, Long> {
    fun existsByUserIdAndProductId(userId: Long, productId: Long): Boolean
    fun deleteByUserIdAndProductId(userId: Long, productId: Long)
    fun countByProductId(productId: Long): Long
}
