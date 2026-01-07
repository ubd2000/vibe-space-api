package com.vibe.space.creator.internal.domain

import jakarta.persistence.*
import java.time.LocalDateTime

@Entity
@Table(
    name = "portfolio_items",
    indexes = [
        Index(name = "idx_portfolio_items_creator_id", columnList = "creator_id"),
        Index(name = "idx_portfolio_items_active", columnList = "active"),
        Index(name = "idx_portfolio_items_display_order", columnList = "display_order")
    ]
)
internal class PortfolioItem(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long? = null,

    @Column(name = "creator_id", nullable = false)
    var creatorId: Long,

    @Column(nullable = false, length = 200)
    var title: String,

    @Column(length = 2000)
    var description: String? = null,

    @Column(length = 500)
    var imageUrl: String? = null,

    @Column(length = 500)
    var projectUrl: String? = null,

    @Column(nullable = false)
    var displayOrder: Int = 0,

    @Column(nullable = false)
    var active: Boolean = true,

    @Column(nullable = false, updatable = false)
    val createdAt: LocalDateTime = LocalDateTime.now(),

    @Column(nullable = false)
    var updatedAt: LocalDateTime = LocalDateTime.now()
) {
    @PreUpdate
    fun preUpdate() {
        updatedAt = LocalDateTime.now()
    }
}
