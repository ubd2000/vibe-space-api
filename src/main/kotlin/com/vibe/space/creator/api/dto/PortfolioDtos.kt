package com.vibe.space.creator.api.dto

import com.vibe.space.creator.internal.domain.PortfolioItem

data class PortfolioItemResponse(
    val id: Long,
    val creatorId: Long,
    val title: String,
    val description: String?,
    val imageUrl: String?,
    val projectUrl: String?,
    val displayOrder: Int,
    val active: Boolean,
    val createdAt: String,
    val updatedAt: String
)

data class CreatePortfolioItemRequest(
    val creatorId: Long,
    val title: String,
    val description: String? = null,
    val imageUrl: String? = null,
    val projectUrl: String? = null,
    val displayOrder: Int = 0
)

data class UpdatePortfolioItemRequest(
    val title: String? = null,
    val description: String? = null,
    val imageUrl: String? = null,
    val projectUrl: String? = null,
    val displayOrder: Int? = null,
    val active: Boolean? = null
)

internal fun PortfolioItem.toResponse() = PortfolioItemResponse(
    id = this.id!!,
    creatorId = this.creatorId,
    title = this.title,
    description = this.description,
    imageUrl = this.imageUrl,
    projectUrl = this.projectUrl,
    displayOrder = this.displayOrder,
    active = this.active,
    createdAt = this.createdAt.toString(),
    updatedAt = this.updatedAt.toString()
)
