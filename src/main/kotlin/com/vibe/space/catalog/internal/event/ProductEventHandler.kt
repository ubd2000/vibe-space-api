package com.vibe.space.catalog.internal.event

import com.vibe.space.catalog.api.events.ProductCreatedEvent
import com.vibe.space.catalog.api.events.ProductStockChangedEvent
import org.slf4j.LoggerFactory
import org.springframework.modulith.events.ApplicationModuleListener
import org.springframework.stereotype.Component

/**
 * 내부 이벤트 핸들러
 * internal 패키지에 위치하여 다른 모듈에서 접근 불가
 */
@Component
internal class ProductEventHandler {

    private val logger = LoggerFactory.getLogger(javaClass)

    @ApplicationModuleListener
    fun handleProductCreated(event: ProductCreatedEvent) {
        logger.info("Product created: ${event.productName} (ID: ${event.productId})")
        // 추가 비즈니스 로직 처리
    }

    @ApplicationModuleListener
    fun handleStockChanged(event: ProductStockChangedEvent) {
        logger.info("Product ${event.productId} stock changed: ${event.previousStock} -> ${event.newStock}")
        // 재고 부족 알림 등의 로직 처리
        if (event.newStock < 10) {
            logger.warn("Low stock alert for product ${event.productId}: ${event.newStock} remaining")
        }
    }
}
