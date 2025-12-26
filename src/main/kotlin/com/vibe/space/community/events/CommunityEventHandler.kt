package com.vibe.space.community.events

import com.vibe.space.catalog.api.ProductService
import com.vibe.space.community.api.events.ReviewCreatedEvent
import com.vibe.space.community.api.events.ReviewDeletedEvent
import com.vibe.space.community.internal.repository.ReviewRepository
import org.springframework.modulith.events.ApplicationModuleListener
import org.springframework.stereotype.Component

/**
 * Community 모듈 이벤트 핸들러
 * 다른 모듈의 이벤트를 수신하여 통계를 업데이트합니다.
 *
 * Phase 1 개선: Repository 직접 접근 대신 Service API를 통한 모듈 간 통신
 *
 * Note: This is NOT in the internal package because it depends on other modules' services.
 * Spring Modulith requires cross-module dependencies to be from non-internal components.
 */
@Component
class CommunityEventHandler(
    private val reviewRepository: ReviewRepository,
    private val productService: ProductService
) {

    /**
     * 리뷰 생성 시 제품 평점 재계산
     */
    @ApplicationModuleListener
    fun handleReviewCreated(event: ReviewCreatedEvent) {
        recalculateProductRating(event.productId)
    }

    /**
     * 리뷰 삭제 시 제품 평점 재계산
     */
    @ApplicationModuleListener
    fun handleReviewDeleted(event: ReviewDeletedEvent) {
        recalculateProductRating(event.productId)
    }

    private fun recalculateProductRating(productId: Long) {
        val averageRating = reviewRepository.calculateAverageRatingForProduct(productId) ?: 0.0
        val reviewCount = reviewRepository.countReviewsForProduct(productId)

        // Service API를 통해 제품 평점 업데이트
        productService.updateRating(productId, averageRating, reviewCount.toInt())
    }
}
