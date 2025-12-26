package com.vibe.space.community.internal.domain

import jakarta.persistence.*
import java.time.LocalDateTime

@Entity
@Table(
    name = "comments",
    indexes = [
        Index(name = "idx_comments_post_id", columnList = "post_id"),
        Index(name = "idx_comments_author_id", columnList = "author_id"),
        Index(name = "idx_comments_parent_id", columnList = "parent_id"),
        Index(name = "idx_comments_created_at", columnList = "created_at")
    ]
)
class Comment(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long? = null,

    @Column(name = "post_id", nullable = false)
    var postId: Long, // Reference to Post.id

    @Column(name = "author_id", nullable = false)
    var authorId: Long, // Reference to User.id

    @Column(name = "parent_id")
    var parentId: Long? = null, // For nested comments/replies

    @Column(nullable = false, length = 1000)
    var content: String,

    @Column(nullable = false)
    var likes: Int = 0,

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
        if (other !is Comment) return false
        return id != null && id == other.id
    }

    override fun hashCode(): Int = javaClass.hashCode()

    override fun toString(): String {
        return "Comment(id=$id, postId=$postId, authorId=$authorId)"
    }
}
