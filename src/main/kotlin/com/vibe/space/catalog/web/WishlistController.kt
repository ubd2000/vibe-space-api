package com.vibe.space.catalog.web

import com.vibe.space.catalog.api.WishlistService
import com.vibe.space.catalog.api.dto.AddToWishlistRequest
import com.vibe.space.catalog.api.dto.WishlistItemResponse
import io.swagger.v3.oas.annotations.tags.Tag
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@Tag(name = "Wishlist", description = "찜하기 API")
@RestController
@RequestMapping("/api/wishlists")
class WishlistController(
    private val wishlistService: WishlistService
) {

    @PostMapping
    fun addToWishlist(@RequestBody request: AddToWishlistRequest): ResponseEntity<WishlistItemResponse> {
        val item = wishlistService.addToWishlist(request.userId, request.productId)
        return ResponseEntity.status(HttpStatus.CREATED).body(item)
    }

    @DeleteMapping("/user/{userId}/product/{productId}")
    fun removeFromWishlist(
        @PathVariable userId: Long,
        @PathVariable productId: Long
    ): ResponseEntity<Void> {
        val removed = wishlistService.removeFromWishlist(userId, productId)
        return if (removed) ResponseEntity.noContent().build()
        else ResponseEntity.notFound().build()
    }

    @GetMapping("/user/{userId}")
    fun getUserWishlist(@PathVariable userId: Long): ResponseEntity<List<WishlistItemResponse>> {
        val items = wishlistService.getUserWishlist(userId)
        return ResponseEntity.ok(items)
    }

    @GetMapping("/user/{userId}/product/{productId}/exists")
    fun isInWishlist(
        @PathVariable userId: Long,
        @PathVariable productId: Long
    ): ResponseEntity<Boolean> {
        val exists = wishlistService.isInWishlist(userId, productId)
        return ResponseEntity.ok(exists)
    }
}
