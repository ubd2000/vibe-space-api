package com.vibe.space.community.internal.service

import com.vibe.space.community.api.PostService
import com.vibe.space.community.api.dto.PostResponse
import com.vibe.space.community.api.dto.toResponse
import com.vibe.space.community.api.events.PostCreatedEvent
import com.vibe.space.community.api.events.PostViewedEvent
import com.vibe.space.community.internal.domain.Post
import com.vibe.space.community.internal.repository.PostRepository
import org.springframework.context.ApplicationEventPublisher
import org.springframework.data.repository.findByIdOrNull
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDateTime

@Service
@Transactional(readOnly = true)
internal class PostServiceImpl(
    private val postRepository: PostRepository,
    private val events: ApplicationEventPublisher
) : PostService {

    override fun getAllPosts(): List<PostResponse> {
        return postRepository.findAll().filter { !it.isDeleted() }.map { it.toResponse() }
    }

    override fun getActivePosts(): List<PostResponse> {
        return postRepository.findByActiveTrueAndDeletedAtIsNullOrderByCreatedAtDesc().map { it.toResponse() }
    }

    override fun getPostById(id: Long): PostResponse? {
        return postRepository.findByIdOrNull(id)?.takeIf { !it.isDeleted() }?.toResponse()
    }

    override fun getPostsByAuthorId(authorId: Long): List<PostResponse> {
        return postRepository.findByAuthorIdAndDeletedAtIsNull(authorId).map { it.toResponse() }
    }

    override fun getPostsByCategory(category: String): List<PostResponse> {
        return postRepository.findByCategoryAndActiveTrueAndDeletedAtIsNull(category).map { it.toResponse() }
    }

    override fun getPinnedPosts(): List<PostResponse> {
        return postRepository.findPinnedPosts().map { it.toResponse() }
    }

    @Transactional
    override fun createPost(authorId: Long, title: String, content: String, category: String, imageUrl: String?): PostResponse {
        val preview = if (content.length > 200) content.substring(0, 200) + "..." else content

        val post = Post(
            authorId = authorId,
            title = title,
            content = content,
            contentPreview = preview,
            category = category,
            imageUrl = imageUrl
        )
        val saved = postRepository.save(post)

        events.publishEvent(PostCreatedEvent(
            postId = saved.id!!,
            authorId = saved.authorId,
            title = saved.title,
            category = saved.category
        ))

        return saved.toResponse()
    }

    @Transactional
    override fun updatePost(id: Long, title: String?, content: String?, category: String?, imageUrl: String?): PostResponse? {
        val post = postRepository.findByIdOrNull(id)?.takeIf { !it.isDeleted() } ?: return null

        title?.let { post.title = it }
        content?.let {
            post.content = it
            post.contentPreview = if (it.length > 200) it.substring(0, 200) + "..." else it
        }
        category?.let { post.category = it }
        imageUrl?.let { post.imageUrl = it }

        return postRepository.save(post).toResponse()
    }

    @Transactional
    override fun incrementViews(id: Long) {
        val post = postRepository.findByIdOrNull(id)?.takeIf { !it.isDeleted() } ?: return
        post.views++
        postRepository.save(post)

        events.publishEvent(PostViewedEvent(postId = id))
    }

    @Transactional
    override fun incrementLikes(id: Long): PostResponse? {
        val post = postRepository.findByIdOrNull(id)?.takeIf { !it.isDeleted() } ?: return null
        post.likes++
        return postRepository.save(post).toResponse()
    }

    @Transactional
    override fun pinPost(id: Long): PostResponse? {
        val post = postRepository.findByIdOrNull(id)?.takeIf { !it.isDeleted() } ?: return null
        post.pinned = true
        return postRepository.save(post).toResponse()
    }

    @Transactional
    override fun unpinPost(id: Long): PostResponse? {
        val post = postRepository.findByIdOrNull(id)?.takeIf { !it.isDeleted() } ?: return null
        post.pinned = false
        return postRepository.save(post).toResponse()
    }

    @Transactional
    override fun deactivatePost(id: Long): Boolean {
        val post = postRepository.findByIdOrNull(id)?.takeIf { !it.isDeleted() } ?: return false
        post.active = false
        postRepository.save(post)
        return true
    }
}
