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

    @Query("SELECT DISTINCT p FROM Product p JOIN p.tags t WHERE t = :tag AND p.active = true AND p.deletedAt IS NULL")
    fun findByTag(tag: String): List<Product>
    @Query("""
        SELECT p FROM Product p
        LEFT JOIN p.category c
        WHERE p.active = true
        AND p.deletedAt IS NULL
        AND (:query IS NULL OR LOWER(p.name) LIKE LOWER(CONCAT('%', :query, '%')) OR LOWER(p.description) LIKE LOWER(CONCAT('%', :query, '%')))
        AND (:categorySlug IS NULL OR c.slug = :categorySlug)
        AND (:minPrice IS NULL OR p.price >= :minPrice)
        AND (:maxPrice IS NULL OR p.price <= :maxPrice)
        ORDER BY p.createdAt DESC
    """)
    fun searchProducts(
        @org.springframework.data.repository.query.Param("query") query: String?,
        @org.springframework.data.repository.query.Param("categorySlug") categorySlug: String?,
        @org.springframework.data.repository.query.Param("minPrice") minPrice: java.math.BigDecimal?,
        @org.springframework.data.repository.query.Param("maxPrice") maxPrice: java.math.BigDecimal?
    ): List<Product>
}
