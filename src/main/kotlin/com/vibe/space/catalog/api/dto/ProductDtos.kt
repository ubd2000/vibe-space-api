package com.vibe.space.catalog.api.dto

import com.vibe.space.catalog.internal.domain.Product
import java.math.BigDecimal

/**
 * Product Request DTOs
 */
data class CreateProductRequest(
    val name: String,
    val description: String?,
    val price: BigDecimal,
    val stock: Int
)

data class UpdateStockRequest(
    val newStock: Int
)

/**
 * Product Response DTOs
 */
data class ProductResponse(
    val id: Long,
    val name: String,
    val description: String?,
    val price: BigDecimal,
    val originalPrice: BigDecimal?,
    val discountPercent: Double?,
    val stock: Int,
    val sales: Int,
    val rating: Double,
    val reviewCount: Int,
    val views: Int,
    val likes: Int,
    val active: Boolean,
    val featured: Boolean,
    val creatorId: Long?,
    val categoryId: Long?,
    val images: List<String>,
    val createdAt: String
)

/**
 * Extension function for mapping
 */
fun Product.toResponse() = ProductResponse(
    id = this.id!!,
    name = this.name,
    description = this.description,
    price = this.price,
    originalPrice = this.originalPrice,
    discountPercent = this.discountPercent,
    stock = this.stock,
    sales = this.sales,
    rating = this.rating,
    reviewCount = this.reviewCount,
    views = this.views,
    likes = this.likes,
    active = this.active,
    featured = this.featured,
    creatorId = this.creatorId,
    categoryId = this.category?.id,
    images = this.images.toList(),
    createdAt = this.createdAt.toString()
)
