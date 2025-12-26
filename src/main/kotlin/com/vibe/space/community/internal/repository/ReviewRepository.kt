package com.vibe.space.community.internal.repository

import com.vibe.space.community.internal.domain.Review
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository

@Repository
interface ReviewRepository : JpaRepository<Review, Long> {

    fun findByProductIdAndDeletedAtIsNull(productId: Long): List<Review>

    fun findByUserIdAndDeletedAtIsNull(userId: Long): List<Review>

    @Query("""
        SELECT r FROM Review r
        WHERE r.productId = :productId
        AND r.deletedAt IS NULL
        ORDER BY r.createdAt DESC
    """)
    fun findRecentReviewsByProduct(productId: Long): List<Review>

    @Query("""
        SELECT AVG(r.rating) FROM Review r
        WHERE r.productId = :productId
        AND r.deletedAt IS NULL
    """)
    fun calculateAverageRatingForProduct(productId: Long): Double?

    @Query("""
        SELECT COUNT(r) FROM Review r
        WHERE r.productId = :productId
        AND r.deletedAt IS NULL
    """)
    fun countReviewsForProduct(productId: Long): Long

    fun existsByProductIdAndUserId(productId: Long, userId: Long): Boolean
}
