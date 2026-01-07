package com.vibe.space.catalog.api.events

import java.time.LocalDateTime

data class WishlistItemAddedEvent(
    val userId: Long,
    val productId: Long,
    val occurredAt: LocalDateTime = LocalDateTime.now()
)

data class WishlistItemRemovedEvent(
    val userId: Long,
    val productId: Long,
    val occurredAt: LocalDateTime = LocalDateTime.now()
)
