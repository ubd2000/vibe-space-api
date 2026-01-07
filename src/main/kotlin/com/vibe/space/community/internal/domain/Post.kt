package com.vibe.space.community.internal.domain

import jakarta.persistence.*
import org.hibernate.annotations.Comment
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
    @Comment("게시글 ID")
    val id: Long? = null,

    @Column(nullable = false, length = 300)
    @Comment("제목")
    var title: String,

    @Column(name = "author_id", nullable = false)
    @Comment("작성자 ID")
    var authorId: Long,

    @Column(nullable = false, columnDefinition = "TEXT")
    @Comment("본문 내용")
    var content: String,

    @Column(length = 1000)
    @Comment("내용 미리보기")
    var contentPreview: String? = null,

    @Column(length = 500)
    @Comment("대표 이미지 URL")
    var imageUrl: String? = null,

    @Column(nullable = false, length = 50)
    @Comment("카테고리")
    var category: String,

    @Column(nullable = false)
    @Comment("조회수")
    var views: Int = 0,

    @Column(nullable = false)
    @Comment("좋아요 수")
    var likes: Int = 0,

    @Column(nullable = false)
    @Comment("댓글 수")
    var commentCount: Int = 0,

    @Column(nullable = false)
    @Comment("고정 게시글 여부")
    var pinned: Boolean = false,

    @Column(nullable = false)
    @Comment("활성화 상태")
    var active: Boolean = true,

    @Column(nullable = false, updatable = false)
    @Comment("생성 시간")
    val createdAt: LocalDateTime = LocalDateTime.now(),

    @Column(nullable = false)
    @Comment("수정 시간")
    var updatedAt: LocalDateTime = LocalDateTime.now(),

    @Column
    @Comment("삭제 시간 (소프트 삭제)")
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
