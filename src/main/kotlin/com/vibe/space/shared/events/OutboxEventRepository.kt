package com.vibe.space.shared.events

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import java.time.LocalDateTime

/**
 * Phase 5: Outbox Event Repository
 * 미발행 이벤트를 조회하고 관리합니다.
 */
@Repository
interface OutboxEventRepository : JpaRepository<OutboxEvent, Long> {

    /**
     * 미발행 이벤트 조회 (발행 순서대로)
     */
    @Query("""
        SELECT e FROM OutboxEvent e
        WHERE e.publishedAt IS NULL
        ORDER BY e.createdAt ASC
    """)
    fun findUnpublishedEvents(): List<OutboxEvent>

    /**
     * 재시도 제한을 초과하지 않은 미발행 이벤트 조회
     */
    @Query("""
        SELECT e FROM OutboxEvent e
        WHERE e.publishedAt IS NULL
        AND e.retryCount < :maxRetries
        ORDER BY e.createdAt ASC
    """)
    fun findUnpublishedEventsWithinRetryLimit(maxRetries: Int): List<OutboxEvent>

    /**
     * 특정 기간 이전에 발행된 이벤트 조회 (정리용)
     */
    fun findByPublishedAtBefore(cutoffDate: LocalDateTime): List<OutboxEvent>

    /**
     * Aggregate별 이벤트 조회
     */
    fun findByAggregateTypeAndAggregateIdOrderByCreatedAtAsc(
        aggregateType: String,
        aggregateId: String
    ): List<OutboxEvent>
}
