package com.vibe.space.catalog.internal.domain

import jakarta.persistence.*
import org.hibernate.annotations.Comment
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
    @Comment("상품 ID")
    val id: Long? = null,

    @Column(nullable = false, length = 200)
    @Comment("상품명")
    var name: String,

    @Column(length = 2000)
    @Comment("상품 설명")
    var description: String? = null,

    @Column(nullable = false, precision = 10, scale = 2)
    @Comment("판매 가격")
    var price: BigDecimal,

    @Column(precision = 10, scale = 2)
    @Comment("원가")
    var originalPrice: BigDecimal? = null,

    @Column
    @Comment("할인율 (%)")
    var discountPercent: Double? = null,

    @Column(nullable = false)
    @Comment("재고 수량")
    var stock: Int = 0,

    @Column(name = "creator_id")
    @Comment("크리에이터 ID (느슨한 결합)")
    var creatorId: Long? = null,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id")
    var category: Category? = null,

    // 통계
    @Column(nullable = false)
    @Comment("좋아요 수")
    var likes: Int = 0,

    @Column(nullable = false)
    @Comment("조회수")
    var views: Int = 0,

    @Column(nullable = false)
    @Comment("판매 수량")
    var sales: Int = 0,

    @Column(nullable = false)
    @Comment("평균 평점")
    var rating: Double = 0.0,

    @Column(nullable = false)
    @Comment("리뷰 개수")
    var reviewCount: Int = 0,

    // 별도 테이블에 저장되는 컬렉션
    @ElementCollection
    @CollectionTable(
        name = "product_images",
        joinColumns = [JoinColumn(name = "product_id")]
    )
    @Column(name = "image_url", length = 500)
    @OrderColumn(name = "display_order")
    @Comment("상품 이미지 URL 목록")
    var images: MutableList<String> = mutableListOf(),

    @ElementCollection
    @CollectionTable(
        name = "product_tags",
        joinColumns = [JoinColumn(name = "product_id")],
        indexes = [Index(name = "idx_product_tags_tag", columnList = "tag")]
    )
    @Column(name = "tag", length = 50)
    @Comment("상품 태그")
    var tags: MutableSet<String> = mutableSetOf(),

    @ElementCollection
    @CollectionTable(
        name = "product_features",
        joinColumns = [JoinColumn(name = "product_id")]
    )
    @Column(name = "feature", length = 200)
    @OrderColumn(name = "display_order")
    @Comment("상품 특징")
    var features: MutableList<String> = mutableListOf(),

    @ElementCollection
    @CollectionTable(
        name = "product_formats",
        joinColumns = [JoinColumn(name = "product_id")]
    )
    @Column(name = "format", length = 50)
    @Comment("파일 형식")
    var formats: MutableSet<String> = mutableSetOf(),

    @Column(nullable = false)
    @Comment("활성화 상태")
    var active: Boolean = true,

    @Column(nullable = false)
    @Comment("추천 상품 여부")
    var featured: Boolean = false,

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
        if (other !is Product) return false
        return id != null && id == other.id
    }

    override fun hashCode(): Int = javaClass.hashCode()

    override fun toString(): String {
        return "Product(id=$id, name='$name', price=$price)"
    }
}
