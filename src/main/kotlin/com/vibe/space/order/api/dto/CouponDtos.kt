package com.vibe.space.order.api.dto

import com.vibe.space.order.internal.domain.Coupon
import java.math.BigDecimal

data class CouponResponse(
    val id: Long,
    val code: String,
    val name: String,
    val description: String?,
    val discountType: String,
    val discountValue: BigDecimal,
    val minPurchaseAmount: BigDecimal?,
    val maxDiscountAmount: BigDecimal?,
    val maxUses: Int?,
    val currentUses: Int,
    val validFrom: String,
    val validUntil: String,
    val active: Boolean
)

data class CouponValidationResponse(
    val valid: Boolean,
    val coupon: CouponResponse?,
    val discountAmount: BigDecimal?,
    val message: String?
)

data class ApplyCouponRequest(
    val userId: Long,
    val couponCode: String,
    val purchaseAmount: BigDecimal
)

internal fun Coupon.toResponse() = CouponResponse(
    id = this.id!!,
    code = this.code,
    name = this.name,
    description = this.description,
    discountType = this.discountType.name,
    discountValue = this.discountValue,
    minPurchaseAmount = this.minPurchaseAmount,
    maxDiscountAmount = this.maxDiscountAmount,
    maxUses = this.maxUses,
    currentUses = this.currentUses,
    validFrom = this.validFrom.toString(),
    validUntil = this.validUntil.toString(),
    active = this.active
)
