package com.vibe.space.catalog.api.events

import java.time.LocalDateTime

/**
 * 제품 생성 이벤트
 * 다른 모듈에서 구독 가능
 */
data class ProductCreatedEvent(
    val productId: Long,
    val productName: String,
    val occurredAt: LocalDateTime = LocalDateTime.now()
)

/**
 * 제품 재고 변경 이벤트
 */
data class ProductStockChangedEvent(
    val productId: Long,
    val previousStock: Int,
    val newStock: Int,
    val occurredAt: LocalDateTime = LocalDateTime.now()
)
