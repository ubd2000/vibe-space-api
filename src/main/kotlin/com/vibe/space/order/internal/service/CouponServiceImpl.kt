package com.vibe.space.order.internal.service

import com.vibe.space.order.api.CouponService
import com.vibe.space.order.api.dto.CouponResponse
import com.vibe.space.order.api.dto.CouponValidationResponse
import com.vibe.space.order.api.dto.toResponse
import com.vibe.space.order.internal.domain.UserCoupon
import com.vibe.space.order.internal.repository.CouponRepository
import com.vibe.space.order.internal.repository.UserCouponRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.math.BigDecimal

@Service
@Transactional(readOnly = true)
internal class CouponServiceImpl(
    private val couponRepository: CouponRepository,
    private val userCouponRepository: UserCouponRepository
) : CouponService {

    override fun validateCoupon(code: String, purchaseAmount: BigDecimal): CouponValidationResponse {
        val coupon = couponRepository.findByCode(code)
            ?: return CouponValidationResponse(
                valid = false,
                coupon = null,
                discountAmount = null,
                message = "Coupon not found"
            )

        if (!coupon.isValid()) {
            return CouponValidationResponse(
                valid = false,
                coupon = coupon.toResponse(),
                discountAmount = null,
                message = "Coupon is not valid or has expired"
            )
        }

        val discount = coupon.calculateDiscount(purchaseAmount)
        if (discount == BigDecimal.ZERO) {
            return CouponValidationResponse(
                valid = false,
                coupon = coupon.toResponse(),
                discountAmount = null,
                message = "Purchase amount does not meet minimum requirement"
            )
        }

        return CouponValidationResponse(
            valid = true,
            coupon = coupon.toResponse(),
            discountAmount = discount,
            message = "Coupon is valid"
        )
    }

    @Transactional
    override fun applyCoupon(
        userId: Long,
        couponCode: String,
        orderId: Long,
        purchaseAmount: BigDecimal
    ): BigDecimal {
        val coupon = couponRepository.findByCode(couponCode)
            ?: throw IllegalArgumentException("Coupon not found")

        if (!coupon.isValid()) {
            throw IllegalArgumentException("Coupon is not valid")
        }

        val discount = coupon.calculateDiscount(purchaseAmount)
        if (discount == BigDecimal.ZERO) {
            throw IllegalArgumentException("Coupon cannot be applied to this purchase")
        }

        // 사용 내역 저장
        val userCoupon = UserCoupon(
            userId = userId,
            coupon = coupon,
            orderId = orderId,
            discountAmount = discount
        )
        userCouponRepository.save(userCoupon)

        // 사용 횟수 증가
        coupon.currentUses++
        couponRepository.save(coupon)

        return discount
    }

    override fun getUserCoupons(userId: Long): List<CouponResponse> {
        return userCouponRepository.findByUserId(userId)
            .map { it.coupon.toResponse() }
    }
}
