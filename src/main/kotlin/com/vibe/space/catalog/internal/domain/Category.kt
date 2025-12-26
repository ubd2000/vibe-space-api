package com.vibe.space.catalog.internal.domain

import jakarta.persistence.*
import java.time.LocalDateTime

@Entity
@Table(
    name = "categories",
    indexes = [
        Index(name = "idx_categories_parent_id", columnList = "parent_id"),
        Index(name = "idx_categories_level", columnList = "level"),
        Index(name = "idx_categories_slug", columnList = "slug", unique = true)
    ]
)
class Category(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long? = null,

    @Column(nullable = false, length = 100)
    var name: String,

    @Column(nullable = false, unique = true, length = 150)
    var slug: String,

    @Column(length = 500)
    var description: String? = null,

    @Column(length = 500)
    var iconUrl: String? = null,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_id")
    var parent: Category? = null,

    @Column(nullable = false)
    var level: Int = 1, // 1 = top level, 2 = subcategory, 3 = leaf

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

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is Category) return false
        return id != null && id == other.id
    }

    override fun hashCode(): Int = javaClass.hashCode()

    override fun toString(): String {
        return "Category(id=$id, name='$name', level=$level)"
    }
}
