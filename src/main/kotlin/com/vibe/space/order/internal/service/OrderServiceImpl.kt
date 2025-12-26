package com.vibe.space.order.internal.service

import com.vibe.space.order.api.OrderService
import com.vibe.space.order.api.OrderStatus
import com.vibe.space.order.api.dto.OrderItemData
import com.vibe.space.order.api.dto.OrderResponse
import com.vibe.space.order.api.dto.toResponse
import com.vibe.space.order.api.events.OrderCompletedEvent
import com.vibe.space.order.api.events.OrderCreatedEvent
import com.vibe.space.order.api.events.OrderItemInfo
import com.vibe.space.order.api.events.OrderStatusChangedEvent
import com.vibe.space.order.internal.domain.Order
import com.vibe.space.order.internal.domain.OrderItem
import com.vibe.space.order.internal.repository.OrderRepository
import org.springframework.context.ApplicationEventPublisher
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.math.BigDecimal
import java.time.LocalDateTime
import java.util.UUID

@Service
@Transactional(readOnly = true)
internal class OrderServiceImpl(
    private val orderRepository: OrderRepository,
    private val events: ApplicationEventPublisher
) : OrderService {

    override fun getAllOrders(): List<OrderResponse> {
        return orderRepository.findAll().map { it.toResponse() }
    }

    override fun getOrderById(id: Long): OrderResponse? {
        return orderRepository.findById(id).orElse(null)?.toResponse()
    }

    override fun getOrderByOrderNumber(orderNumber: String): OrderResponse? {
        return orderRepository.findByOrderNumber(orderNumber)?.toResponse()
    }

    override fun getOrdersByUserId(userId: Long): List<OrderResponse> {
        return orderRepository.findByUserIdOrderByCreatedAtDesc(userId).map { it.toResponse() }
    }

    override fun getOrdersByStatus(status: OrderStatus): List<OrderResponse> {
        return orderRepository.findByStatus(status).map { it.toResponse() }
    }

    @Transactional
    override fun createOrder(
        userId: Long,
        items: List<OrderItemData>,
        subtotal: BigDecimal,
        tax: BigDecimal
    ): OrderResponse {
        val orderNumber = generateOrderNumber()
        val total = subtotal + tax

        val order = Order(
            userId = userId,
            orderNumber = orderNumber,
            subtotal = subtotal,
            tax = tax,
            total = total
        )

        // Add order items
        items.forEach { itemData ->
            val orderItem = OrderItem(
                productId = itemData.productId,
                productName = itemData.productName,
                creatorId = itemData.creatorId,
                unitPrice = itemData.unitPrice,
                quantity = itemData.quantity,
                subtotal = itemData.unitPrice.multiply(BigDecimal(itemData.quantity))
            )
            order.addItem(orderItem)
        }

        val savedOrder = orderRepository.save(order)

        // 주문 생성 이벤트 발행
        events.publishEvent(
            OrderCreatedEvent(
                orderId = savedOrder.id!!,
                userId = savedOrder.userId,
                orderNumber = savedOrder.orderNumber,
                total = savedOrder.total
            )
        )

        return savedOrder.toResponse()
    }

    @Transactional
    override fun updateOrderStatus(id: Long, newStatus: OrderStatus): OrderResponse? {
        val order = orderRepository.findById(id).orElse(null) ?: return null
        val previousStatus = order.status

        order.status = newStatus

        // Update timestamps based on status
        when (newStatus) {
            OrderStatus.PAID -> order.paidAt = LocalDateTime.now()
            OrderStatus.COMPLETED -> order.completedAt = LocalDateTime.now()
            else -> {}
        }

        val updatedOrder = orderRepository.save(order)

        // 상태 변경 이벤트 발행
        events.publishEvent(
            OrderStatusChangedEvent(
                orderId = updatedOrder.id!!,
                previousStatus = previousStatus,
                newStatus = newStatus
            )
        )

        // 주문 완료 시 추가 이벤트 발행
        if (newStatus == OrderStatus.COMPLETED) {
            events.publishEvent(
                OrderCompletedEvent(
                    orderId = updatedOrder.id!!,
                    userId = updatedOrder.userId,
                    orderNumber = updatedOrder.orderNumber,
                    items = updatedOrder.items.map {
                        OrderItemInfo(
                            productId = it.productId,
                            productName = it.productName,
                            quantity = it.quantity,
                            creatorId = it.creatorId
                        )
                    }
                )
            )
        }

        return updatedOrder.toResponse()
    }

    @Transactional
    override fun updatePaymentInfo(
        id: Long,
        paymentMethod: String,
        paymentTransactionId: String
    ): OrderResponse? {
        val order = orderRepository.findById(id).orElse(null) ?: return null

        order.paymentMethod = paymentMethod
        order.paymentTransactionId = paymentTransactionId

        return orderRepository.save(order).toResponse()
    }

    private fun generateOrderNumber(): String {
        val timestamp = System.currentTimeMillis()
        val random = UUID.randomUUID().toString().substring(0, 8).uppercase()
        return "ORD-$timestamp-$random"
    }
}
