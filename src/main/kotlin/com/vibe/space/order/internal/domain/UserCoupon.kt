package com.vibe.space.order.internal.domain

import jakarta.persistence.*
import java.math.BigDecimal
import java.time.LocalDateTime

@Entity
@Table(
    name = "user_coupons",
    indexes = [
        Index(name = "idx_user_coupons_user_id", columnList = "user_id"),
        Index(name = "idx_user_coupons_coupon_id", columnList = "coupon_id"),
        Index(name = "idx_user_coupons_order_id", columnList = "order_id")
    ]
)
internal class UserCoupon(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long? = null,

    @Column(name = "user_id", nullable = false)
    var userId: Long,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "coupon_id", nullable = false)
    var coupon: Coupon,

    @Column(name = "order_id")
    var orderId: Long? = null,

    @Column(nullable = false, precision = 10, scale = 2)
    var discountAmount: BigDecimal,

    @Column(nullable = false, updatable = false)
    val usedAt: LocalDateTime = LocalDateTime.now()
)
