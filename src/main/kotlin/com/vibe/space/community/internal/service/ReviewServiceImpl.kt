package com.vibe.space.community.internal.service

import com.vibe.space.community.api.ReviewService
import com.vibe.space.community.api.dto.ReviewResponse
import com.vibe.space.community.api.dto.toResponse
import com.vibe.space.community.api.events.ReviewCreatedEvent
import com.vibe.space.community.api.events.ReviewDeletedEvent
import com.vibe.space.community.internal.domain.Review
import com.vibe.space.community.internal.repository.ReviewRepository
import org.springframework.context.ApplicationEventPublisher
import org.springframework.data.repository.findByIdOrNull
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDateTime

@Service
@Transactional(readOnly = true)
internal class ReviewServiceImpl(
    private val reviewRepository: ReviewRepository,
    private val events: ApplicationEventPublisher
) : ReviewService {

    override fun getAllReviews(): List<ReviewResponse> {
        return reviewRepository.findAll().filter { !it.isDeleted() }.map { it.toResponse() }
    }

    override fun getReviewById(id: Long): ReviewResponse? {
        return reviewRepository.findByIdOrNull(id)?.takeIf { !it.isDeleted() }?.toResponse()
    }

    override fun getReviewsByProductId(productId: Long): List<ReviewResponse> {
        return reviewRepository.findByProductIdAndDeletedAtIsNull(productId).map { it.toResponse() }
    }

    override fun getReviewsByUserId(userId: Long): List<ReviewResponse> {
        return reviewRepository.findByUserIdAndDeletedAtIsNull(userId).map { it.toResponse() }
    }

    override fun getVerifiedReviews(productId: Long): List<ReviewResponse> {
        return reviewRepository.findByProductIdAndDeletedAtIsNull(productId)
            .filter { it.verified }
            .map { it.toResponse() }
    }

    @Transactional
    override fun createReview(productId: Long, userId: Long, rating: Int, content: String): ReviewResponse {
        val review = Review(
            productId = productId,
            userId = userId,
            rating = rating,
            content = content
        )
        val saved = reviewRepository.save(review)

        events.publishEvent(ReviewCreatedEvent(
            reviewId = saved.id!!,
            productId = saved.productId,
            userId = saved.userId,
            rating = saved.rating
        ))

        return saved.toResponse()
    }

    @Transactional
    override fun updateReview(id: Long, rating: Int?, content: String?): ReviewResponse? {
        val review = reviewRepository.findByIdOrNull(id)?.takeIf { !it.isDeleted() } ?: return null

        rating?.let { review.rating = it }
        content?.let { review.content = it }

        return reviewRepository.save(review).toResponse()
    }

    @Transactional
    override fun deleteReview(id: Long): Boolean {
        val review = reviewRepository.findByIdOrNull(id)?.takeIf { !it.isDeleted() } ?: return false

        review.deletedAt = LocalDateTime.now()
        reviewRepository.save(review)

        events.publishEvent(ReviewDeletedEvent(
            reviewId = id,
            productId = review.productId
        ))

        return true
    }

    @Transactional
    override fun markHelpful(id: Long): ReviewResponse? {
        val review = reviewRepository.findByIdOrNull(id)?.takeIf { !it.isDeleted() } ?: return null
        review.helpfulCount++
        return reviewRepository.save(review).toResponse()
    }
}
