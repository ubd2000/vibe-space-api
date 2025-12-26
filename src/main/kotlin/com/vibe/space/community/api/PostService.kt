package com.vibe.space.community.api

import com.vibe.space.community.api.dto.PostResponse

interface PostService {
    fun getAllPosts(): List<PostResponse>
    fun getActivePosts(): List<PostResponse>
    fun getPostById(id: Long): PostResponse?
    fun getPostsByAuthorId(authorId: Long): List<PostResponse>
    fun getPostsByCategory(category: String): List<PostResponse>
    fun getPinnedPosts(): List<PostResponse>
    fun createPost(authorId: Long, title: String, content: String, category: String, imageUrl: String?): PostResponse
    fun updatePost(id: Long, title: String?, content: String?, category: String?, imageUrl: String?): PostResponse?
    fun incrementViews(id: Long)
    fun incrementLikes(id: Long): PostResponse?
    fun pinPost(id: Long): PostResponse?
    fun unpinPost(id: Long): PostResponse?
    fun deactivatePost(id: Long): Boolean
}
