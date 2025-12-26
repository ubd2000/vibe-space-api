package com.vibe.space.catalog.internal.repository

import com.vibe.space.catalog.internal.domain.Category
import com.vibe.space.catalog.internal.domain.Product
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository

@Repository
interface ProductRepository : JpaRepository<Product, Long> {

    fun findByActiveTrue(): List<Product>

    @Query("SELECT p FROM Product p WHERE p.active = true AND p.stock > 0 AND p.deletedAt IS NULL")
    fun findAvailableProducts(): List<Product>

    fun findByNameContainingIgnoreCase(name: String): List<Product>

    fun findByCreatorId(creatorId: Long): List<Product>

    fun findByCategory(category: Category): List<Product>

    @Query("SELECT p FROM Product p WHERE p.active = true AND p.deletedAt IS NULL ORDER BY p.rating DESC, p.reviewCount DESC")
    fun findTopRatedProducts(): List<Product>

    @Query("SELECT p FROM Product p WHERE p.active = true AND p.deletedAt IS NULL ORDER BY p.sales DESC")
    fun findBestSellingProducts(): List<Product>

    @Query("SELECT p FROM Product p WHERE p.featured = true AND p.active = true AND p.deletedAt IS NULL")
    fun findFeaturedProducts(): List<Product>

    @Query("""
        SELECT p FROM Product p
        WHERE p.active = true
        AND p.deletedAt IS NULL
        AND :tag MEMBER OF p.tags
    """)
    fun findByTag(tag: String): List<Product>
}
