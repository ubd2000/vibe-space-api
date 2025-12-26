package com.vibe.space.catalog.internal.domain

import jakarta.persistence.*
import java.math.BigDecimal
import java.time.LocalDateTime

@Entity
@Table(
    name = "products",
    indexes = [
        Index(name = "idx_products_creator_id", columnList = "creator_id"),
        Index(name = "idx_products_category_id", columnList = "category_id"),
        Index(name = "idx_products_active", columnList = "active"),
        Index(name = "idx_products_rating", columnList = "rating"),
        Index(name = "idx_products_created_at", columnList = "created_at")
    ]
)
class Product(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long? = null,

    @Column(nullable = false, length = 200)
    var name: String,

    @Column(length = 2000)
    var description: String? = null,

    @Column(nullable = false, precision = 10, scale = 2)
    var price: BigDecimal,

    @Column(precision = 10, scale = 2)
    var originalPrice: BigDecimal? = null,

    @Column
    var discountPercent: Double? = null,

    @Column(nullable = false)
    var stock: Int = 0,

    @Column(name = "creator_id")
    var creatorId: Long? = null, // Reference to Creator.id - loose coupling

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id")
    var category: Category? = null,

    // Statistics
    @Column(nullable = false)
    var likes: Int = 0,

    @Column(nullable = false)
    var views: Int = 0,

    @Column(nullable = false)
    var sales: Int = 0,

    @Column(nullable = false)
    var rating: Double = 0.0,

    @Column(nullable = false)
    var reviewCount: Int = 0,

    // Collections stored in separate tables
    @ElementCollection
    @CollectionTable(
        name = "product_images",
        joinColumns = [JoinColumn(name = "product_id")]
    )
    @Column(name = "image_url", length = 500)
    @OrderColumn(name = "display_order")
    var images: MutableList<String> = mutableListOf(),

    @ElementCollection
    @CollectionTable(
        name = "product_tags",
        joinColumns = [JoinColumn(name = "product_id")],
        indexes = [Index(name = "idx_product_tags_tag", columnList = "tag")]
    )
    @Column(name = "tag", length = 50)
    var tags: MutableSet<String> = mutableSetOf(),

    @ElementCollection
    @CollectionTable(
        name = "product_features",
        joinColumns = [JoinColumn(name = "product_id")]
    )
    @Column(name = "feature", length = 200)
    @OrderColumn(name = "display_order")
    var features: MutableList<String> = mutableListOf(),

    @ElementCollection
    @CollectionTable(
        name = "product_formats",
        joinColumns = [JoinColumn(name = "product_id")]
    )
    @Column(name = "format", length = 50)
    var formats: MutableSet<String> = mutableSetOf(),

    @Column(nullable = false)
    var active: Boolean = true,

    @Column(nullable = false)
    var featured: Boolean = false,

    @Column(nullable = false, updatable = false)
    val createdAt: LocalDateTime = LocalDateTime.now(),

    @Column(nullable = false)
    var updatedAt: LocalDateTime = LocalDateTime.now(),

    @Column
    var deletedAt: LocalDateTime? = null // Soft delete
) {
    @PreUpdate
    fun preUpdate() {
        updatedAt = LocalDateTime.now()
    }

    fun isDeleted(): Boolean = deletedAt != null

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is Product) return false
        return id != null && id == other.id
    }

    override fun hashCode(): Int = javaClass.hashCode()

    override fun toString(): String {
        return "Product(id=$id, name='$name', price=$price)"
    }
}
