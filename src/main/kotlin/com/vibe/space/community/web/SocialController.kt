package com.vibe.space.community.web

import com.vibe.space.community.internal.domain.ProductLike
import com.vibe.space.community.internal.repository.ProductLikeRepository
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.tags.Tag
import org.springframework.transaction.annotation.Transactional
import org.springframework.web.bind.annotation.*
import org.springframework.http.ResponseEntity

@RestController
@RequestMapping("/api/products")
@Tag(name = "Product Likes", description = "Product Like Management")
class SocialController(
    private val productLikeRepository: ProductLikeRepository
) {

    @PostMapping("/{productId}/like")
    @Transactional
    @Operation(summary = "Toggle like on a product")
    fun toggleLike(@PathVariable productId: Long, @RequestBody request: LikeRequest): ResponseEntity<LikeResponse> {
        val exists = productLikeRepository.existsByUserIdAndProductId(request.userId, productId)
        if (exists) {
            productLikeRepository.deleteByUserIdAndProductId(request.userId, productId)
            return ResponseEntity.ok(LikeResponse(liked = false))
        } else {
            productLikeRepository.save(ProductLike(userId = request.userId, productId = productId))
            return ResponseEntity.ok(LikeResponse(liked = true))
        }
    }

    @GetMapping("/{productId}/like")
    @Operation(summary = "Check if product is liked by user")
    fun isLiked(@PathVariable productId: Long, @RequestParam userId: Long): ResponseEntity<Boolean> {
        val liked = productLikeRepository.existsByUserIdAndProductId(userId, productId)
        return ResponseEntity.ok(liked)
    }
}

data class LikeRequest(
    val userId: Long
)

data class LikeResponse(
    val liked: Boolean
)
