package com.vibe.space.catalog.api

import com.vibe.space.catalog.internal.domain.Category

interface CategoryService {

    fun getAllCategories(): List<Category>

    fun getTopLevelCategories(): List<Category>

    fun getCategoryById(id: Long): Category?

    fun getCategoryBySlug(slug: String): Category?

    fun getSubcategories(parent: Category): List<Category>

    fun getSubcategoriesById(parentId: Long): List<Category>

    fun getCategoriesByLevel(level: Int): List<Category>

    fun createCategory(
        name: String,
        slug: String,
        description: String? = null,
        parent: Category? = null,
        level: Int = 1,
        displayOrder: Int = 0
    ): Category

    fun updateCategory(
        id: Long,
        name: String? = null,
        description: String? = null,
        displayOrder: Int? = null,
        iconUrl: String? = null
    ): Category?

    fun deactivateCategory(id: Long): Boolean
}
