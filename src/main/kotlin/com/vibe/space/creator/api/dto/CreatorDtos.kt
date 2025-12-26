package com.vibe.space.creator.api.dto

import com.vibe.space.creator.internal.domain.Creator
import com.vibe.space.creator.internal.domain.CreatorStats

/**
 * Request DTOs
 */
data class CreateCreatorRequest(
    val userId: Long,
    val displayName: String,
    val description: String? = null,
    val avatarUrl: String? = null
)

data class UpdateCreatorRequest(
    val displayName: String? = null,
    val description: String? = null,
    val avatarUrl: String? = null
)

/**
 * Response DTOs
 */
data class CreatorResponse(
    val id: Long,
    val userId: Long,
    val displayName: String,
    val description: String?,
    val avatarUrl: String?,
    val verified: Boolean,
    val active: Boolean,
    val stats: CreatorStatsResponse,
    val createdAt: String,
    val verifiedAt: String?
)

data class CreatorStatsResponse(
    val followers: Int,
    val totalSales: Int,
    val rating: Double,
    val totalReviews: Int
)

/**
 * Extension functions for mapping
 */
fun Creator.toResponse() = CreatorResponse(
    id = this.id!!,
    userId = this.userId,
    displayName = this.displayName,
    description = this.description,
    avatarUrl = this.avatarUrl,
    verified = this.verified,
    active = this.active,
    stats = this.stats.toResponse(),
    createdAt = this.createdAt.toString(),
    verifiedAt = this.verifiedAt?.toString()
)

fun CreatorStats.toResponse() = CreatorStatsResponse(
    followers = this.followers,
    totalSales = this.totalSales,
    rating = this.rating,
    totalReviews = this.totalReviews
)
