package com.vibe.space.community.web

import com.vibe.space.community.api.ReviewService
import com.vibe.space.community.api.dto.*
import io.swagger.v3.oas.annotations.tags.Tag
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@Tag(name = "Review", description = "리뷰 관리 API")
@RestController
@RequestMapping("/api/reviews")
class ReviewController(
    private val reviewService: ReviewService
) {

    @GetMapping
    fun getAllReviews(): ResponseEntity<List<ReviewResponse>> {
        val reviews = reviewService.getAllReviews()
        return ResponseEntity.ok(reviews)
    }

    @GetMapping("/{reviewId}")
    fun getReview(@PathVariable reviewId: Long): ResponseEntity<ReviewResponse> {
        val review = reviewService.getReviewById(reviewId)
            ?: return ResponseEntity.notFound().build()
        return ResponseEntity.ok(review)
    }

    @GetMapping("/product/{productId}")
    fun getReviewsByProduct(@PathVariable productId: Long): ResponseEntity<List<ReviewResponse>> {
        val reviews = reviewService.getReviewsByProductId(productId)
        return ResponseEntity.ok(reviews)
    }

    @GetMapping("/user/{userId}")
    fun getReviewsByUser(@PathVariable userId: Long): ResponseEntity<List<ReviewResponse>> {
        val reviews = reviewService.getReviewsByUserId(userId)
        return ResponseEntity.ok(reviews)
    }

    @PostMapping
    fun createReview(@RequestBody request: CreateReviewRequest): ResponseEntity<ReviewResponse> {
        val review = reviewService.createReview(
            productId = request.productId,
            userId = request.userId,
            rating = request.rating,
            content = request.content
        )
        return ResponseEntity.status(HttpStatus.CREATED).body(review)
    }

    @PatchMapping("/{reviewId}")
    fun updateReview(
        @PathVariable reviewId: Long,
        @RequestBody request: UpdateReviewRequest
    ): ResponseEntity<ReviewResponse> {
        val review = reviewService.updateReview(reviewId, request.rating, request.content)
            ?: return ResponseEntity.notFound().build()
        return ResponseEntity.ok(review)
    }

    @DeleteMapping("/{reviewId}")
    fun deleteReview(@PathVariable reviewId: Long): ResponseEntity<Void> {
        val deleted = reviewService.deleteReview(reviewId)
        return if (deleted) {
            ResponseEntity.noContent().build()
        } else {
            ResponseEntity.notFound().build()
        }
    }

    @PostMapping("/{reviewId}/helpful")
    fun markHelpful(@PathVariable reviewId: Long): ResponseEntity<ReviewResponse> {
        val review = reviewService.markHelpful(reviewId)
            ?: return ResponseEntity.notFound().build()
        return ResponseEntity.ok(review)
    }
}
