package com.vibe.space.order.api

import com.vibe.space.order.api.dto.CouponResponse
import com.vibe.space.order.api.dto.CouponValidationResponse
import java.math.BigDecimal

interface CouponService {
    fun validateCoupon(code: String, purchaseAmount: BigDecimal): CouponValidationResponse
    fun applyCoupon(userId: Long, couponCode: String, orderId: Long, purchaseAmount: BigDecimal): BigDecimal
    fun getUserCoupons(userId: Long): List<CouponResponse>
}
