package com.vibe.space.creator.api.events

import java.time.LocalDateTime

data class CreatorFollowedEvent(
    val followerId: Long,
    val creatorId: Long,
    val occurredAt: LocalDateTime = LocalDateTime.now()
)

data class CreatorUnfollowedEvent(
    val followerId: Long,
    val creatorId: Long,
    val occurredAt: LocalDateTime = LocalDateTime.now()
)
