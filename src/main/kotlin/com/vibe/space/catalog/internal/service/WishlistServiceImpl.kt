package com.vibe.space.catalog.internal.service

import com.vibe.space.catalog.api.WishlistService
import com.vibe.space.catalog.api.dto.WishlistItemResponse
import com.vibe.space.catalog.api.dto.toResponse
import com.vibe.space.catalog.api.events.WishlistItemAddedEvent
import com.vibe.space.catalog.api.events.WishlistItemRemovedEvent
import com.vibe.space.catalog.internal.domain.WishlistItem
import com.vibe.space.catalog.internal.repository.WishlistRepository
import org.springframework.context.ApplicationEventPublisher
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
@Transactional(readOnly = true)
internal class WishlistServiceImpl(
    private val wishlistRepository: WishlistRepository,
    private val events: ApplicationEventPublisher
) : WishlistService {

    @Transactional
    override fun addToWishlist(userId: Long, productId: Long): WishlistItemResponse {
        // 이미 존재하는지 확인
        val existing = wishlistRepository.findByUserIdAndProductId(userId, productId)
        if (existing != null) {
            return existing.toResponse()
        }

        val item = WishlistItem(
            userId = userId,
            productId = productId
        )
        val saved = wishlistRepository.save(item)

        events.publishEvent(
            WishlistItemAddedEvent(
                userId = userId,
                productId = productId
            )
        )

        return saved.toResponse()
    }

    @Transactional
    override fun removeFromWishlist(userId: Long, productId: Long): Boolean {
        val item = wishlistRepository.findByUserIdAndProductId(userId, productId) ?: return false
        wishlistRepository.delete(item)

        events.publishEvent(
            WishlistItemRemovedEvent(
                userId = userId,
                productId = productId
            )
        )

        return true
    }

    override fun getUserWishlist(userId: Long): List<WishlistItemResponse> {
        return wishlistRepository.findByUserId(userId).map { it.toResponse() }
    }

    override fun isInWishlist(userId: Long, productId: Long): Boolean {
        return wishlistRepository.existsByUserIdAndProductId(userId, productId)
    }
}
