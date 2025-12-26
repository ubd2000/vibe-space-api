package com.vibe.space.user.api.events

import com.vibe.space.user.api.UserRole
import java.time.LocalDateTime

/**
 * 사용자 생성 이벤트
 */
data class UserCreatedEvent(
    val userId: Long,
    val username: String,
    val email: String,
    val role: UserRole,
    val occurredAt: LocalDateTime = LocalDateTime.now()
)

/**
 * 사용자 정보 업데이트 이벤트
 */
data class UserUpdatedEvent(
    val userId: Long,
    val username: String,
    val occurredAt: LocalDateTime = LocalDateTime.now()
)

/**
 * 사용자 삭제 이벤트
 */
data class UserDeletedEvent(
    val userId: Long,
    val occurredAt: LocalDateTime = LocalDateTime.now()
)

/**
 * 사용자 역할 변경 이벤트
 */
data class UserRoleChangedEvent(
    val userId: Long,
    val previousRole: UserRole,
    val newRole: UserRole,
    val occurredAt: LocalDateTime = LocalDateTime.now()
)
