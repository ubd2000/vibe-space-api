package com.vibe.space.catalog.internal.domain

import jakarta.persistence.*
import java.time.LocalDateTime

@Entity
@Table(
    name = "wishlist_items",
    indexes = [
        Index(name = "idx_wishlist_items_user_id", columnList = "user_id"),
        Index(name = "idx_wishlist_items_product_id", columnList = "product_id")
    ],
    uniqueConstraints = [
        UniqueConstraint(name = "uk_wishlist_user_product", columnNames = ["user_id", "product_id"])
    ]
)
internal class WishlistItem(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long? = null,

    @Column(name = "user_id", nullable = false)
    var userId: Long,

    @Column(name = "product_id", nullable = false)
    var productId: Long,

    @Column(nullable = false, updatable = false)
    val addedAt: LocalDateTime = LocalDateTime.now()
)
