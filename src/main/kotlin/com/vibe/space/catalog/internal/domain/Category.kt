package com.vibe.space.catalog.internal.domain

import jakarta.persistence.*
import org.hibernate.annotations.Comment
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
    @Comment("카테고리 ID")
    val id: Long? = null,

    @Column(nullable = false, length = 100)
    @Comment("카테고리명")
    var name: String,

    @Column(nullable = false, unique = true, length = 150)
    @Comment("URL 친화적 카테고리명")
    var slug: String,

    @Column(length = 500)
    @Comment("카테고리 설명")
    var description: String? = null,

    @Column(length = 500)
    @Comment("아이콘 이미지 URL")
    var iconUrl: String? = null,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_id")
    var parent: Category? = null,

    @Column(nullable = false)
    @Comment("카테고리 레벨 (1=최상위, 2=하위, 3=말단)")
    var level: Int = 1,

    @Column(nullable = false)
    @Comment("표시 순서")
    var displayOrder: Int = 0,

    @Column(nullable = false)
    @Comment("활성화 상태")
    var active: Boolean = true,

    @Column(nullable = false, updatable = false)
    @Comment("생성 시간")
    val createdAt: LocalDateTime = LocalDateTime.now(),

    @Column(nullable = false)
    @Comment("수정 시간")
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
