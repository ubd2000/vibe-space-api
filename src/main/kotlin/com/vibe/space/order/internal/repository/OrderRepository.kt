package com.vibe.space.order.internal.repository

import com.vibe.space.order.api.OrderStatus
import com.vibe.space.order.internal.domain.Order
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import java.time.LocalDateTime

@Repository
interface OrderRepository : JpaRepository<Order, Long> {

    fun findByOrderNumber(orderNumber: String): Order?

    fun findByUserIdOrderByCreatedAtDesc(userId: Long): List<Order>

    fun findByStatus(status: OrderStatus): List<Order>

    @Query("""
        SELECT o FROM Order o
        WHERE o.userId = :userId
        AND o.status = :status
        ORDER BY o.createdAt DESC
    """)
    fun findByUserIdAndStatus(userId: Long, status: OrderStatus): List<Order>

    @Query("""
        SELECT o FROM Order o
        WHERE o.createdAt BETWEEN :startDate AND :endDate
        ORDER BY o.createdAt DESC
    """)
    fun findOrdersByDateRange(startDate: LocalDateTime, endDate: LocalDateTime): List<Order>
}
