package com.vibe.space.community.api.dto

import com.vibe.space.community.internal.domain.Post

data class CreatePostRequest(
    val authorId: Long,
    val title: String,
    val content: String,
    val category: String,
    val imageUrl: String? = null
)

data class UpdatePostRequest(
    val title: String? = null,
    val content: String? = null,
    val category: String? = null,
    val imageUrl: String? = null
)

data class PostResponse(
    val id: Long,
    val authorId: Long,
    val title: String,
    val content: String,
    val contentPreview: String?,
    val imageUrl: String?,
    val category: String,
    val views: Int,
    val likes: Int,
    val commentCount: Int,
    val pinned: Boolean,
    val active: Boolean,
    val createdAt: String,
    val updatedAt: String
)

fun Post.toResponse() = PostResponse(
    id = this.id!!,
    authorId = this.authorId,
    title = this.title,
    content = this.content,
    contentPreview = this.contentPreview,
    imageUrl = this.imageUrl,
    category = this.category,
    views = this.views,
    likes = this.likes,
    commentCount = this.commentCount,
    pinned = this.pinned,
    active = this.active,
    createdAt = this.createdAt.toString(),
    updatedAt = this.updatedAt.toString()
)
