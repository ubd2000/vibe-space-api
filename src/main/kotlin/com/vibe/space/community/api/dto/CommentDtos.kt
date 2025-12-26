package com.vibe.space.community.api.dto

import com.vibe.space.community.internal.domain.Comment

data class CreateCommentRequest(
    val postId: Long,
    val authorId: Long,
    val content: String,
    val parentId: Long? = null
)

data class UpdateCommentRequest(
    val content: String
)

data class CommentResponse(
    val id: Long,
    val postId: Long,
    val authorId: Long,
    val parentId: Long?,
    val content: String,
    val likes: Int,
    val active: Boolean,
    val createdAt: String,
    val updatedAt: String
)

fun Comment.toResponse() = CommentResponse(
    id = this.id!!,
    postId = this.postId,
    authorId = this.authorId,
    parentId = this.parentId,
    content = this.content,
    likes = this.likes,
    active = this.active,
    createdAt = this.createdAt.toString(),
    updatedAt = this.updatedAt.toString()
)
