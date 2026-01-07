package com.vibe.space.order.internal.repository

import com.vibe.space.order.internal.domain.Coupon
import com.vibe.space.order.internal.domain.UserCoupon
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

@Repository
internal interface CouponRepository : JpaRepository<Coupon, Long> {
    fun findByCode(code: String): Coupon?
    fun findByActiveTrue(): List<Coupon>
}

@Repository
internal interface UserCouponRepository : JpaRepository<UserCoupon, Long> {
    fun findByUserId(userId: Long): List<UserCoupon>
    fun findByOrderId(orderId: Long): List<UserCoupon>
    fun existsByUserIdAndCouponId(userId: Long, couponId: Long): Boolean
}
