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
 * 참고: 이 클래스는 다른 모듈의 서비스에 의존하기 때문에 internal 패키지에 위치하지 않습니다.
 * Spring Modulith는 모듈 간 의존성이 non-internal 컴포넌트로부터 이루어져야 합니다.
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
