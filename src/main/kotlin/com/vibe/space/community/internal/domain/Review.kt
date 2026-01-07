package com.vibe.space.community.internal.domain

import jakarta.persistence.*
import org.hibernate.annotations.Comment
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
    @Comment("리뷰 ID")
    val id: Long? = null,

    @Column(name = "product_id", nullable = false)
    @Comment("상품 ID")
    var productId: Long,

    @Column(name = "user_id", nullable = false)
    @Comment("사용자 ID")
    var userId: Long,

    @Column(nullable = false)
    @Comment("평점 (1-5점)")
    var rating: Int,

    @Column(nullable = false, length = 2000)
    @Comment("리뷰 내용")
    var content: String,

    @Column(nullable = false)
    @Comment("도움됨 수")
    var helpfulCount: Int = 0,

    @Column(nullable = false)
    @Comment("구매 확인된 리뷰 여부")
    var verified: Boolean = false,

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
        if (other !is Review) return false
        return id != null && id == other.id
    }

    override fun hashCode(): Int = javaClass.hashCode()

    override fun toString(): String {
        return "Review(id=$id, productId=$productId, rating=$rating)"
    }
}
