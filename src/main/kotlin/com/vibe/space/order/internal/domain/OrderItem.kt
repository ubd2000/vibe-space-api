package com.vibe.space.order.internal.domain

import jakarta.persistence.*
import org.hibernate.annotations.Comment
import java.math.BigDecimal
import java.time.LocalDateTime

@Entity
@Table(
    name = "order_items",
    indexes = [
        Index(name = "idx_order_items_order_id", columnList = "order_id"),
        Index(name = "idx_order_items_product_id", columnList = "product_id")
    ]
)
class OrderItem(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Comment("주문 항목 ID")
    val id: Long? = null,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false)
    var order: Order? = null,

    @Column(name = "product_id", nullable = false)
    @Comment("상품 ID")
    var productId: Long,

    @Column(nullable = false, length = 200)
    @Comment("상품명 (구매 시점 스냅샷)")
    var productName: String,

    @Column(name = "creator_id")
    @Comment("크리에이터 ID")
    var creatorId: Long? = null,

    @Column(nullable = false, precision = 10, scale = 2)
    @Comment("단가")
    var unitPrice: BigDecimal,

    @Column(nullable = false)
    @Comment("수량")
    var quantity: Int = 1,

    @Column(nullable = false, precision = 10, scale = 2)
    @Comment("소계 금액")
    var subtotal: BigDecimal,

    @Column(nullable = false, updatable = false)
    @Comment("생성 시간")
    val createdAt: LocalDateTime = LocalDateTime.now()
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is OrderItem) return false
        return id != null && id == other.id
    }

    override fun hashCode(): Int = javaClass.hashCode()

    override fun toString(): String {
        return "OrderItem(id=$id, productName='$productName', quantity=$quantity)"
    }
}
