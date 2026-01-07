package com.vibe.space.community.internal.domain

import jakarta.persistence.*
import org.hibernate.annotations.Comment as ColumnComment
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
    @ColumnComment("댓글 ID")
    val id: Long? = null,

    @Column(name = "post_id", nullable = false)
    @ColumnComment("게시글 ID")
    var postId: Long,

    @Column(name = "author_id", nullable = false)
    @ColumnComment("작성자 ID")
    var authorId: Long,

    @Column(name = "parent_id")
    @ColumnComment("부모 댓글 ID (대댓글인 경우)")
    var parentId: Long? = null,

    @Column(nullable = false, length = 1000)
    @ColumnComment("댓글 내용")
    var content: String,

    @Column(nullable = false)
    @ColumnComment("좋아요 수")
    var likes: Int = 0,

    @Column(nullable = false)
    @ColumnComment("활성화 상태")
    var active: Boolean = true,

    @Column(nullable = false, updatable = false)
    @ColumnComment("생성 시간")
    val createdAt: LocalDateTime = LocalDateTime.now(),

    @Column(nullable = false)
    @ColumnComment("수정 시간")
    var updatedAt: LocalDateTime = LocalDateTime.now(),

    @Column
    @ColumnComment("삭제 시간 (소프트 삭제)")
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
