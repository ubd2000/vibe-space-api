package com.vibe.space.creator.api.dto

import com.vibe.space.creator.internal.domain.Follow

data class FollowResponse(
    val id: Long,
    val followerId: Long,
    val creatorId: Long,
    val followedAt: String
)

data class FollowRequest(
    val followerId: Long,
    val creatorId: Long
)

internal fun Follow.toResponse() = FollowResponse(
    id = this.id!!,
    followerId = this.followerId,
    creatorId = this.creatorId,
    followedAt = this.followedAt.toString()
)
