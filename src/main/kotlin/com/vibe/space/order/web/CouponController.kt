package com.vibe.space.order.web

import com.vibe.space.order.api.CouponService
import com.vibe.space.order.api.dto.ApplyCouponRequest
import com.vibe.space.order.api.dto.CouponResponse
import com.vibe.space.order.api.dto.CouponValidationResponse
import io.swagger.v3.oas.annotations.tags.Tag
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import java.math.BigDecimal

@Tag(name = "Coupon", description = "쿠폰 API")
@RestController
@RequestMapping("/api/coupons")
class CouponController(
    private val couponService: CouponService
) {

    @GetMapping("/{code}")
    fun validateCoupon(
        @PathVariable code: String,
        @RequestParam purchaseAmount: BigDecimal
    ): ResponseEntity<CouponValidationResponse> {
        val validation = couponService.validateCoupon(code, purchaseAmount)
        return ResponseEntity.ok(validation)
    }

    @PostMapping("/apply")
    fun applyCoupon(@RequestBody request: ApplyCouponRequest): ResponseEntity<Map<String, BigDecimal>> {
        val discount = couponService.applyCoupon(
            request.userId,
            request.couponCode,
            0L, // orderId는 주문 생성 후 업데이트
            request.purchaseAmount
        )
        return ResponseEntity.ok(mapOf("discountAmount" to discount))
    }

    @GetMapping("/user/{userId}")
    fun getUserCoupons(@PathVariable userId: Long): ResponseEntity<List<CouponResponse>> {
        val coupons = couponService.getUserCoupons(userId)
        return ResponseEntity.ok(coupons)
    }
}
