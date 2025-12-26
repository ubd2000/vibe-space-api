package com.vibe.space.shared.events

import jakarta.persistence.*
import java.time.LocalDateTime

/**
 * Phase 5: Transactional Outbox Pattern
 * 이벤트 발행의 신뢰성을 보장하기 위한 Outbox 테이블 엔티티
 */
@Entity
@Table(
    name = "event_outbox",
    indexes = [
        Index(name = "idx_event_outbox_published_at", columnList = "published_at"),
        Index(name = "idx_event_outbox_created_at", columnList = "created_at"),
        Index(name = "idx_event_outbox_aggregate", columnList = "aggregate_type,aggregate_id")
    ]
)
class OutboxEvent(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long? = null,

    @Column(name = "aggregate_type", nullable = false, length = 100)
    var aggregateType: String,

    @Column(name = "aggregate_id", nullable = false, length = 100)
    var aggregateId: String,

    @Column(name = "event_type", nullable = false, length = 200)
    var eventType: String,

    @Column(name = "event_version", nullable = false, length = 20)
    var eventVersion: String = "1.0",

    @Column(nullable = false, columnDefinition = "TEXT")
    var payload: String,

    @Column(name = "created_at", nullable = false, updatable = false)
    val createdAt: LocalDateTime = LocalDateTime.now(),

    @Column(name = "published_at")
    var publishedAt: LocalDateTime? = null,

    @Column(name = "retry_count", nullable = false)
    var retryCount: Int = 0,

    @Column(name = "last_error", columnDefinition = "TEXT")
    var lastError: String? = null
) {
    /**
     * 이벤트가 발행되었는지 확인
     */
    fun isPublished(): Boolean = publishedAt != null

    /**
     * 이벤트를 발행됨으로 표시
     */
    fun markAsPublished() {
        publishedAt = LocalDateTime.now()
    }

    /**
     * 재시도 횟수 증가 및 에러 기록
     */
    fun recordFailure(error: String) {
        retryCount++
        lastError = error
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is OutboxEvent) return false
        return id != null && id == other.id
    }

    override fun hashCode(): Int = javaClass.hashCode()

    override fun toString(): String {
        return "OutboxEvent(id=$id, aggregateType='$aggregateType', aggregateId='$aggregateId', eventType='$eventType')"
    }
}
