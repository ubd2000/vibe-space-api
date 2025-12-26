package com.vibe.space.community.api

import com.vibe.space.community.api.dto.CommentResponse

interface CommentService {
    fun getAllComments(): List<CommentResponse>
    fun getCommentById(id: Long): CommentResponse?
    fun getCommentsByPostId(postId: Long): List<CommentResponse>
    fun getReplies(parentCommentId: Long): List<CommentResponse>
    fun createComment(postId: Long, authorId: Long, content: String, parentId: Long?): CommentResponse
    fun updateComment(id: Long, content: String): CommentResponse?
    fun deleteComment(id: Long): Boolean
    fun incrementLikes(id: Long): CommentResponse?
}
