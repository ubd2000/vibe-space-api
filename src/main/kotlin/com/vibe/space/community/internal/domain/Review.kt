package com.vibe.space.community.internal.domain

import jakarta.persistence.*
import java.time.LocalDateTime

@Entity
@Table(
    name = "reviews",
    indexes = [
        Index(name = "idx_reviews_product_id", columnList = "product_id"),
        Index(name = "idx_reviews_user_id", columnList = "user_id"),
        Index(name = "idx_reviews_rating", columnList = "rating"),
        Index(name = "idx_reviews_created_at", columnList = "created_at")
    ]
)
class Review(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long? = null,

    @Column(name = "product_id", nullable = false)
    var productId: Long, // Reference to Product.id

    @Column(name = "user_id", nullable = false)
    var userId: Long, // Reference to User.id

    @Column(nullable = false)
    var rating: Int, // 1-5 stars

    @Column(nullable = false, length = 2000)
    var content: String,

    @Column(nullable = false)
    var helpfulCount: Int = 0,

    @Column(nullable = false)
    var verified: Boolean = false, // Verified purchase

    @Column(nullable = false, updatable = false)
    val createdAt: LocalDateTime = LocalDateTime.now(),

    @Column(nullable = false)
    var updatedAt: LocalDateTime = LocalDateTime.now(),

    @Column
    var deletedAt: LocalDateTime? = null
) {
    @PreUpdate
    fun preUpdate() {
        updatedAt = LocalDateTime.now()
    }

    fun isDeleted(): Boolean = deletedAt != null

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is Review) return false
        return id != null && id == other.id
    }

    override fun hashCode(): Int = javaClass.hashCode()

    override fun toString(): String {
        return "Review(id=$id, productId=$productId, rating=$rating)"
    }
}
