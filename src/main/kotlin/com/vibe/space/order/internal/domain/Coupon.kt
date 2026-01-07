package com.vibe.space.order.internal.domain

import jakarta.persistence.*
import java.math.BigDecimal
import java.time.LocalDateTime

enum class DiscountType {
    PERCENTAGE,
    FIXED_AMOUNT
}

@Entity
@Table(
    name = "coupons",
    indexes = [
        Index(name = "idx_coupons_code", columnList = "code", unique = true),
        Index(name = "idx_coupons_active", columnList = "active"),
        Index(name = "idx_coupons_valid_until", columnList = "valid_until")
    ]
)
internal class Coupon(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long? = null,

    @Column(nullable = false, unique = true, length = 50)
    var code: String,

    @Column(nullable = false, length = 200)
    var name: String,

    @Column(length = 500)
    var description: String? = null,

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    var discountType: DiscountType,

    @Column(nullable = false, precision = 10, scale = 2)
    var discountValue: BigDecimal,

    @Column(precision = 10, scale = 2)
    var minPurchaseAmount: BigDecimal? = null,

    @Column(precision = 10, scale = 2)
    var maxDiscountAmount: BigDecimal? = null,

    @Column
    var maxUses: Int? = null,

    @Column(nullable = false)
    var currentUses: Int = 0,

    @Column(nullable = false)
    var validFrom: LocalDateTime,

    @Column(nullable = false)
    var validUntil: LocalDateTime,

    @Column(nullable = false)
    var active: Boolean = true,

    @Column(nullable = false, updatable = false)
    val createdAt: LocalDateTime = LocalDateTime.now(),

    @Column(nullable = false)
    var updatedAt: LocalDateTime = LocalDateTime.now()
) {
    @PreUpdate
    fun preUpdate() {
        updatedAt = LocalDateTime.now()
    }

    fun isValid(now: LocalDateTime = LocalDateTime.now()): Boolean {
        return active &&
               now.isAfter(validFrom) &&
               now.isBefore(validUntil) &&
               (maxUses == null || currentUses < maxUses!!)
    }

    fun calculateDiscount(purchaseAmount: BigDecimal): BigDecimal {
        if (!isValid()) return BigDecimal.ZERO

        // 최소 구매 금액 체크
        if (minPurchaseAmount != null && purchaseAmount < minPurchaseAmount!!) {
            return BigDecimal.ZERO
        }

        val discount = when (discountType) {
            DiscountType.PERCENTAGE -> purchaseAmount.multiply(discountValue).divide(BigDecimal(100))
            DiscountType.FIXED_AMOUNT -> discountValue
        }

        // 최대 할인 금액 적용
        return if (maxDiscountAmount != null && discount > maxDiscountAmount!!) {
            maxDiscountAmount!!
        } else {
            discount
        }
    }
}
