package com.vibe.space.catalog.internal.repository

import com.vibe.space.catalog.internal.domain.Category
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository

@Repository
interface CategoryRepository : JpaRepository<Category, Long> {

    fun findBySlug(slug: String): Category?

    fun findByParentIsNullAndActiveTrueOrderByDisplayOrderAsc(): List<Category>

    fun findByParentAndActiveTrueOrderByDisplayOrderAsc(parent: Category): List<Category>

    fun findByLevel(level: Int): List<Category>

    @Query("SELECT c FROM Category c WHERE c.parent.id = :parentId AND c.active = true ORDER BY c.displayOrder ASC")
    fun findByParentId(parentId: Long): List<Category>
}
