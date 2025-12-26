package com.vibe.space.order.web

import com.vibe.space.order.api.OrderService
import com.vibe.space.order.api.OrderStatus
import com.vibe.space.order.api.dto.CreateOrderRequest
import com.vibe.space.order.api.dto.OrderResponse
import com.vibe.space.order.api.dto.UpdateOrderStatusRequest
import com.vibe.space.order.api.dto.UpdatePaymentInfoRequest
import io.swagger.v3.oas.annotations.tags.Tag
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@Tag(name = "Order", description = "주문 관리 API")
@RestController
@RequestMapping("/api/orders")
class OrderController(
    private val orderService: OrderService
) {

    /**
     * 주문 생성
     */
    @PostMapping
    fun createOrder(@RequestBody request: CreateOrderRequest): ResponseEntity<OrderResponse> {
        val order = orderService.createOrder(
            userId = request.userId,
            items = request.items,
            subtotal = request.subtotal,
            tax = request.tax
        )
        return ResponseEntity.status(HttpStatus.CREATED).body(order)
    }

    /**
     * 주문 ID로 조회
     */
    @GetMapping("/{orderId}")
    fun getOrder(@PathVariable orderId: Long): ResponseEntity<OrderResponse> {
        val order = orderService.getOrderById(orderId)
            ?: return ResponseEntity.notFound().build()
        return ResponseEntity.ok(order)
    }

    /**
     * 주문 번호로 조회
     */
    @GetMapping("/number/{orderNumber}")
    fun getOrderByNumber(@PathVariable orderNumber: String): ResponseEntity<OrderResponse> {
        val order = orderService.getOrderByOrderNumber(orderNumber)
            ?: return ResponseEntity.notFound().build()
        return ResponseEntity.ok(order)
    }

    /**
     * 사용자의 모든 주문 조회
     */
    @GetMapping("/user/{userId}")
    fun getUserOrders(@PathVariable userId: Long): ResponseEntity<List<OrderResponse>> {
        val orders = orderService.getOrdersByUserId(userId)
        return ResponseEntity.ok(orders)
    }

    /**
     * 상태별 주문 조회
     */
    @GetMapping("/status/{status}")
    fun getOrdersByStatus(@PathVariable status: OrderStatus): ResponseEntity<List<OrderResponse>> {
        val orders = orderService.getOrdersByStatus(status)
        return ResponseEntity.ok(orders)
    }

    /**
     * 주문 상태 변경
     */
    @PatchMapping("/{orderId}/status")
    fun updateOrderStatus(
        @PathVariable orderId: Long,
        @RequestBody request: UpdateOrderStatusRequest
    ): ResponseEntity<OrderResponse> {
        val order = orderService.updateOrderStatus(orderId, request.status)
            ?: return ResponseEntity.notFound().build()
        return ResponseEntity.ok(order)
    }

    /**
     * 결제 정보 업데이트
     */
    @PatchMapping("/{orderId}/payment")
    fun updatePaymentInfo(
        @PathVariable orderId: Long,
        @RequestBody request: UpdatePaymentInfoRequest
    ): ResponseEntity<OrderResponse> {
        val order = orderService.updatePaymentInfo(
            orderId,
            request.paymentMethod,
            request.paymentTransactionId
        ) ?: return ResponseEntity.notFound().build()
        return ResponseEntity.ok(order)
    }
}
