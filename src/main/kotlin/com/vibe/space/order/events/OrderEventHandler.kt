package com.vibe.space.order.events

import com.vibe.space.catalog.api.ProductService
import com.vibe.space.creator.api.CreatorService
import com.vibe.space.order.api.events.OrderCompletedEvent
import org.springframework.modulith.events.ApplicationModuleListener
import org.springframework.stereotype.Component

/**
 * Order 모듈 이벤트 핸들러
 * 주문 완료 시 제품 판매량과 크리에이터 통계를 업데이트합니다.
 *
 * Phase 1 개선: Repository 직접 접근 대신 Service API를 통한 모듈 간 통신
 *
 * 참고: 이 클래스는 다른 모듈의 서비스에 의존하기 때문에 internal 패키지에 위치하지 않습니다.
 * Spring Modulith는 모듈 간 의존성이 non-internal 컴포넌트로부터 이루어져야 합니다.
 */
@Component
class OrderEventHandler(
    private val productService: ProductService,
    private val creatorService: CreatorService
) {

    /**
     * 주문 완료 시 제품 판매량과 크리에이터 통계 업데이트
     */
    @ApplicationModuleListener
    fun handleOrderCompleted(event: OrderCompletedEvent) {
        // 각 주문 아이템에 대해 제품 판매량 업데이트
        event.items.forEach { item ->
            // 제품 판매량 및 재고 업데이트 (Service API 사용)
            productService.updateSalesCount(item.productId, item.quantity)

            // 크리에이터 판매량 증가 (이벤트에 포함된 creatorId 사용)
            item.creatorId?.let { creatorId ->
                creatorService.recordSale(creatorId, item.quantity)
            }
        }
    }
}
