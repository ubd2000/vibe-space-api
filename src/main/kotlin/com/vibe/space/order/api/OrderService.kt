package com.vibe.space.order.api

import com.vibe.space.order.api.dto.OrderItemData
import com.vibe.space.order.api.dto.OrderResponse
import java.math.BigDecimal

interface OrderService {

    fun getAllOrders(): List<OrderResponse>

    fun getOrderById(id: Long): OrderResponse?

    fun getOrderByOrderNumber(orderNumber: String): OrderResponse?

    fun getOrdersByUserId(userId: Long): List<OrderResponse>

    fun getOrdersByStatus(status: OrderStatus): List<OrderResponse>

    fun createOrder(
        userId: Long,
        items: List<OrderItemData>,
        subtotal: BigDecimal,
        tax: BigDecimal = BigDecimal.ZERO
    ): OrderResponse

    fun updateOrderStatus(id: Long, newStatus: OrderStatus): OrderResponse?

    fun updatePaymentInfo(
        id: Long,
        paymentMethod: String,
        paymentTransactionId: String
    ): OrderResponse?
}
