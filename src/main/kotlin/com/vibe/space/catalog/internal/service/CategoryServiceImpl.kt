package com.vibe.space.catalog.internal.service

import com.vibe.space.catalog.api.CategoryService
import com.vibe.space.catalog.internal.domain.Category
import com.vibe.space.catalog.internal.repository.CategoryRepository
import org.springframework.context.ApplicationEventPublisher
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
@Transactional(readOnly = true)
internal class CategoryServiceImpl(
    private val categoryRepository: CategoryRepository,
    private val events: ApplicationEventPublisher
) : CategoryService {

    override fun getAllCategories(): List<Category> {
        return categoryRepository.findAll()
    }

    override fun getTopLevelCategories(): List<Category> {
        return categoryRepository.findByParentIsNullAndActiveTrueOrderByDisplayOrderAsc()
    }

    override fun getCategoryById(id: Long): Category? {
        return categoryRepository.findById(id).orElse(null)
    }

    override fun getCategoryBySlug(slug: String): Category? {
        return categoryRepository.findBySlug(slug)
    }

    override fun getSubcategories(parent: Category): List<Category> {
        return categoryRepository.findByParentAndActiveTrueOrderByDisplayOrderAsc(parent)
    }

    override fun getSubcategoriesById(parentId: Long): List<Category> {
        return categoryRepository.findByParentId(parentId)
    }

    override fun getCategoriesByLevel(level: Int): List<Category> {
        return categoryRepository.findByLevel(level)
    }

    @Transactional
    override fun createCategory(
        name: String,
        slug: String,
        description: String?,
        parent: Category?,
        level: Int,
        displayOrder: Int
    ): Category {
        val category = Category(
            name = name,
            slug = slug,
            description = description,
            parent = parent,
            level = level,
            displayOrder = displayOrder
        )
        return categoryRepository.save(category)
    }

    @Transactional
    override fun updateCategory(
        id: Long,
        name: String?,
        description: String?,
        displayOrder: Int?,
        iconUrl: String?
    ): Category? {
        val category = categoryRepository.findById(id).orElse(null) ?: return null

        name?.let { category.name = it }
        description?.let { category.description = it }
        displayOrder?.let { category.displayOrder = it }
        iconUrl?.let { category.iconUrl = it }

        return categoryRepository.save(category)
    }

    @Transactional
    override fun deactivateCategory(id: Long): Boolean {
        val category = categoryRepository.findById(id).orElse(null) ?: return false
        category.active = false
        categoryRepository.save(category)
        return true
    }
}
