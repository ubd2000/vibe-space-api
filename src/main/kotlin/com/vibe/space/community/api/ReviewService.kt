package com.vibe.space.community.api

import com.vibe.space.community.api.dto.ReviewResponse

interface ReviewService {
    fun getAllReviews(): List<ReviewResponse>
    fun getReviewById(id: Long): ReviewResponse?
    fun getReviewsByProductId(productId: Long): List<ReviewResponse>
    fun getReviewsByUserId(userId: Long): List<ReviewResponse>
    fun getVerifiedReviews(productId: Long): List<ReviewResponse>
    fun createReview(productId: Long, userId: Long, rating: Int, content: String): ReviewResponse
    fun updateReview(id: Long, rating: Int?, content: String?): ReviewResponse?
    fun deleteReview(id: Long): Boolean
    fun markHelpful(id: Long): ReviewResponse?
}
