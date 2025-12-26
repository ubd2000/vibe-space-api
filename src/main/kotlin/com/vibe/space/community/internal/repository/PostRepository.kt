package com.vibe.space.community.internal.repository

import com.vibe.space.community.internal.domain.Post
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository

@Repository
interface PostRepository : JpaRepository<Post, Long> {

    fun findByActiveTrueAndDeletedAtIsNullOrderByCreatedAtDesc(): List<Post>

    fun findByCategoryAndActiveTrueAndDeletedAtIsNull(category: String): List<Post>

    fun findByAuthorIdAndDeletedAtIsNull(authorId: Long): List<Post>

    @Query("""
        SELECT p FROM Post p
        WHERE p.pinned = true
        AND p.active = true
        AND p.deletedAt IS NULL
        ORDER BY p.createdAt DESC
    """)
    fun findPinnedPosts(): List<Post>

    @Query("""
        SELECT p FROM Post p
        WHERE p.active = true
        AND p.deletedAt IS NULL
        ORDER BY p.views DESC
    """)
    fun findMostViewedPosts(): List<Post>
}
