package com.vibe.space.community.internal.repository

import com.vibe.space.community.internal.domain.Comment
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository

@Repository
interface CommentRepository : JpaRepository<Comment, Long> {

    fun findByPostIdAndDeletedAtIsNullOrderByCreatedAtAsc(postId: Long): List<Comment>

    fun findByParentIdAndDeletedAtIsNull(parentId: Long): List<Comment>

    @Query("""
        SELECT COUNT(c) FROM Comment c
        WHERE c.postId = :postId
        AND c.deletedAt IS NULL
    """)
    fun countCommentsByPost(postId: Long): Long
}
