package com.vibe.space.creator.api.events

import java.time.LocalDateTime

/**
 * 크리에이터 생성 이벤트
 */
data class CreatorCreatedEvent(
    val creatorId: Long,
    val userId: Long,
    val displayName: String,
    val occurredAt: LocalDateTime = LocalDateTime.now()
)

/**
 * 크리에이터 검증 이벤트
 */
data class CreatorVerifiedEvent(
    val creatorId: Long,
    val displayName: String,
    val occurredAt: LocalDateTime = LocalDateTime.now()
)

/**
 * 크리에이터 통계 업데이트 이벤트
 */
data class CreatorStatsUpdatedEvent(
    val creatorId: Long,
    val followers: Int,
    val totalSales: Int,
    val rating: Double,
    val occurredAt: LocalDateTime = LocalDateTime.now()
)
