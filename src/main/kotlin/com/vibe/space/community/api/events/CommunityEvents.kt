package com.vibe.space.community.api.events

import java.time.LocalDateTime

/**
 * Phase 4: Event Versioning
 * 모든 이벤트에 버전 정보를 추가하여 향후 MSA 전환 시 하위 호환성 보장
 */

/**
 * 리뷰 생성 이벤트
 * @since 1.0
 */
data class ReviewCreatedEvent(
    val reviewId: Long,
    val productId: Long,
    val userId: Long,
    val rating: Int,
    val occurredAt: LocalDateTime = LocalDateTime.now(),
    val eventVersion: String = "1.0"
)

/**
 * 리뷰 삭제 이벤트
 * @since 1.0
 */
data class ReviewDeletedEvent(
    val reviewId: Long,
    val productId: Long,
    val occurredAt: LocalDateTime = LocalDateTime.now(),
    val eventVersion: String = "1.0"
)

/**
 * 게시글 생성 이벤트
 * @since 1.0
 */
data class PostCreatedEvent(
    val postId: Long,
    val authorId: Long,
    val title: String,
    val category: String,
    val occurredAt: LocalDateTime = LocalDateTime.now(),
    val eventVersion: String = "1.0"
)

/**
 * 게시글 조회 이벤트
 * @since 1.0
 */
data class PostViewedEvent(
    val postId: Long,
    val occurredAt: LocalDateTime = LocalDateTime.now(),
    val eventVersion: String = "1.0"
)

/**
 * 댓글 생성 이벤트
 * @since 1.0
 */
data class CommentCreatedEvent(
    val commentId: Long,
    val postId: Long,
    val authorId: Long,
    val occurredAt: LocalDateTime = LocalDateTime.now(),
    val eventVersion: String = "1.0"
)
