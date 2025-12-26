package com.vibe.space.order.internal.domain

import jakarta.persistence.*
import java.time.LocalDateTime

@Entity
@Table(
    name = "cart_items",
    indexes = [
        Index(name = "idx_cart_items_user_id", columnList = "user_id"),
        Index(name = "idx_cart_items_product_id", columnList = "product_id")
    ],
    uniqueConstraints = [
        UniqueConstraint(name = "uk_cart_user_product", columnNames = ["user_id", "product_id"])
    ]
)
class CartItem(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long? = null,

    @Column(name = "user_id", nullable = false)
    var userId: Long, // Reference to User.id

    @Column(name = "product_id", nullable = false)
    var productId: Long, // Reference to Product.id

    @Column(nullable = false)
    var quantity: Int = 1,

    @Column(nullable = false, updatable = false)
    val addedAt: LocalDateTime = LocalDateTime.now(),

    @Column(nullable = false)
    var updatedAt: LocalDateTime = LocalDateTime.now()
) {
    @PreUpdate
    fun preUpdate() {
        updatedAt = LocalDateTime.now()
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is CartItem) return false
        return id != null && id == other.id
    }

    override fun hashCode(): Int = javaClass.hashCode()

    override fun toString(): String {
        return "CartItem(id=$id, userId=$userId, productId=$productId, quantity=$quantity)"
    }
}
