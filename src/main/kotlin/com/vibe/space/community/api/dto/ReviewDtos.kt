package com.vibe.space.community.api.dto

import com.vibe.space.community.internal.domain.Review

data class CreateReviewRequest(
    val productId: Long,
    val userId: Long,
    val rating: Int,
    val content: String
)

data class UpdateReviewRequest(
    val rating: Int? = null,
    val content: String? = null
)

data class ReviewResponse(
    val id: Long,
    val productId: Long,
    val userId: Long,
    val rating: Int,
    val content: String,
    val helpfulCount: Int,
    val verified: Boolean,
    val createdAt: String,
    val updatedAt: String
)

fun Review.toResponse() = ReviewResponse(
    id = this.id!!,
    productId = this.productId,
    userId = this.userId,
    rating = this.rating,
    content = this.content,
    helpfulCount = this.helpfulCount,
    verified = this.verified,
    createdAt = this.createdAt.toString(),
    updatedAt = this.updatedAt.toString()
)
