package com.vibe.space.order.internal.domain

import com.vibe.space.order.api.OrderStatus
import jakarta.persistence.*
import org.hibernate.annotations.Comment
import java.math.BigDecimal
import java.time.LocalDateTime

@Entity
@Table(
    name = "orders",
    indexes = [
        Index(name = "idx_orders_user_id", columnList = "user_id"),
        Index(name = "idx_orders_status", columnList = "status"),
        Index(name = "idx_orders_created_at", columnList = "created_at")
    ]
)
class Order(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Comment("주문 ID")
    val id: Long? = null,

    @Column(name = "user_id", nullable = false)
    @Comment("사용자 ID")
    var userId: Long,

    @Column(nullable = false, unique = true, length = 50)
    @Comment("주문 번호")
    var orderNumber: String,

    @OneToMany(
        mappedBy = "order",
        cascade = [CascadeType.ALL],
        orphanRemoval = true,
        fetch = FetchType.LAZY
    )
    var items: MutableList<OrderItem> = mutableListOf(),

    @Column(nullable = false, precision = 10, scale = 2)
    @Comment("소계 금액")
    var subtotal: BigDecimal,

    @Column(nullable = false, precision = 10, scale = 2)
    @Comment("세금")
    var tax: BigDecimal = BigDecimal.ZERO,

    @Column(nullable = false, precision = 10, scale = 2)
    @Comment("총 금액")
    var total: BigDecimal,

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Comment("주문 상태 (PENDING, PAID, COMPLETED, CANCELLED, REFUNDED)")
    var status: OrderStatus = OrderStatus.PENDING,

    @Column(length = 50)
    @Comment("결제 수단")
    var paymentMethod: String? = null,

    @Column(length = 100)
    @Comment("결제 트랜잭션 ID")
    var paymentTransactionId: String? = null,

    @Column
    @Comment("결제 완료 시간")
    var paidAt: LocalDateTime? = null,

    @Column
    @Comment("주문 완료 시간")
    var completedAt: LocalDateTime? = null,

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

    fun addItem(item: OrderItem) {
        items.add(item)
        item.order = this
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is Order) return false
        return id != null && id == other.id
    }

    override fun hashCode(): Int = javaClass.hashCode()

    override fun toString(): String {
        return "Order(id=$id, orderNumber='$orderNumber', status=$status)"
    }
}
