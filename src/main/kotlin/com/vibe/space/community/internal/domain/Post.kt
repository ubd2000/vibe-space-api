package com.vibe.space.community.internal.domain

import jakarta.persistence.*
import java.time.LocalDateTime

@Entity
@Table(
    name = "posts",
    indexes = [
        Index(name = "idx_posts_author_id", columnList = "author_id"),
        Index(name = "idx_posts_category", columnList = "category"),
        Index(name = "idx_posts_created_at", columnList = "created_at"),
        Index(name = "idx_posts_views", columnList = "views")
    ]
)
class Post(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long? = null,

    @Column(nullable = false, length = 300)
    var title: String,

    @Column(name = "author_id", nullable = false)
    var authorId: Long, // Reference to User.id

    @Column(nullable = false, columnDefinition = "TEXT")
    var content: String,

    @Column(length = 1000)
    var contentPreview: String? = null,

    @Column(length = 500)
    var imageUrl: String? = null,

    @Column(nullable = false, length = 50)
    var category: String,

    @Column(nullable = false)
    var views: Int = 0,

    @Column(nullable = false)
    var likes: Int = 0,

    @Column(nullable = false)
    var commentCount: Int = 0,

    @Column(nullable = false)
    var pinned: Boolean = false,

    @Column(nullable = false)
    var active: Boolean = true,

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
        if (other !is Post) return false
        return id != null && id == other.id
    }

    override fun hashCode(): Int = javaClass.hashCode()

    override fun toString(): String {
        return "Post(id=$id, title='$title', category='$category')"
    }
}
