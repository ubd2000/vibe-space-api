package com.vibe.space.order.api.events

import com.vibe.space.order.api.OrderStatus
import java.math.BigDecimal
import java.time.LocalDateTime

/**
 * Phase 4: Event Versioning
 * 모든 이벤트에 버전 정보를 추가하여 향후 MSA 전환 시 하위 호환성 보장
 */

/**
 * 주문 생성 이벤트
 * @since 1.0
 */
data class OrderCreatedEvent(
    val orderId: Long,
    val userId: Long,
    val orderNumber: String,
    val total: BigDecimal,
    val occurredAt: LocalDateTime = LocalDateTime.now(),
    val eventVersion: String = "1.0"
)

/**
 * 주문 완료 이벤트
 * @since 1.0
 */
data class OrderCompletedEvent(
    val orderId: Long,
    val userId: Long,
    val orderNumber: String,
    val items: List<OrderItemInfo>,
    val occurredAt: LocalDateTime = LocalDateTime.now(),
    val eventVersion: String = "1.0"
)

/**
 * 주문 아이템 정보
 * 이벤트 처리 시 필요한 모든 정보를 포함하여 추가 조회를 방지합니다.
 */
data class OrderItemInfo(
    val productId: Long,
    val productName: String,
    val quantity: Int,
    val creatorId: Long?  // 크리에이터 판매량 업데이트에 필요
)

/**
 * 주문 상태 변경 이벤트
 * @since 1.0
 */
data class OrderStatusChangedEvent(
    val orderId: Long,
    val previousStatus: OrderStatus,
    val newStatus: OrderStatus,
    val occurredAt: LocalDateTime = LocalDateTime.now(),
    val eventVersion: String = "1.0"
)

/**
 * 장바구니 아이템 추가 이벤트
 * @since 1.0
 */
data class CartItemAddedEvent(
    val userId: Long,
    val productId: Long,
    val quantity: Int,
    val occurredAt: LocalDateTime = LocalDateTime.now(),
    val eventVersion: String = "1.0"
)
