package com.vibe.space.order.api.dto

import com.vibe.space.order.api.OrderStatus
import com.vibe.space.order.internal.domain.Order
import com.vibe.space.order.internal.domain.OrderItem
import java.math.BigDecimal

/**
 * Order Request DTOs
 */
data class CreateOrderRequest(
    val userId: Long,
    val items: List<OrderItemData>,
    val subtotal: BigDecimal,
    val tax: BigDecimal = BigDecimal.ZERO
)

data class OrderItemData(
    val productId: Long,
    val productName: String,
    val unitPrice: BigDecimal,
    val quantity: Int,
    val creatorId: Long? = null  // Optional creator ID for tracking sales
)

data class UpdateOrderStatusRequest(
    val status: OrderStatus
)

data class UpdatePaymentInfoRequest(
    val paymentMethod: String,
    val paymentTransactionId: String
)

/**
 * Order Response DTOs
 */
data class OrderResponse(
    val id: Long,
    val userId: Long,
    val orderNumber: String,
    val status: OrderStatus,
    val subtotal: BigDecimal,
    val tax: BigDecimal,
    val total: BigDecimal,
    val items: List<OrderItemResponse>,
    val createdAt: String,
    val paidAt: String?,
    val completedAt: String?
)

data class OrderItemResponse(
    val id: Long,
    val productId: Long,
    val productName: String,
    val unitPrice: BigDecimal,
    val quantity: Int,
    val subtotal: BigDecimal,
    val creatorId: Long?
)

/**
 * Extension functions for mapping
 */
fun Order.toResponse() = OrderResponse(
    id = this.id!!,
    userId = this.userId,
    orderNumber = this.orderNumber,
    status = this.status,
    subtotal = this.subtotal,
    tax = this.tax,
    total = this.total,
    items = this.items.map { it.toResponse() },
    createdAt = this.createdAt.toString(),
    paidAt = this.paidAt?.toString(),
    completedAt = this.completedAt?.toString()
)

fun OrderItem.toResponse() = OrderItemResponse(
    id = this.id!!,
    productId = this.productId,
    productName = this.productName,
    unitPrice = this.unitPrice,
    quantity = this.quantity,
    subtotal = this.subtotal,
    creatorId = this.creatorId
)
