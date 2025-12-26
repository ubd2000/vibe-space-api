package com.vibe.space.community.internal.service

import com.vibe.space.community.api.CommentService
import com.vibe.space.community.api.dto.CommentResponse
import com.vibe.space.community.api.dto.toResponse
import com.vibe.space.community.api.events.CommentCreatedEvent
import com.vibe.space.community.internal.domain.Comment
import com.vibe.space.community.internal.repository.CommentRepository
import org.springframework.context.ApplicationEventPublisher
import org.springframework.data.repository.findByIdOrNull
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDateTime

@Service
@Transactional(readOnly = true)
internal class CommentServiceImpl(
    private val commentRepository: CommentRepository,
    private val events: ApplicationEventPublisher
) : CommentService {

    override fun getAllComments(): List<CommentResponse> {
        return commentRepository.findAll().filter { !it.isDeleted() }.map { it.toResponse() }
    }

    override fun getCommentById(id: Long): CommentResponse? {
        return commentRepository.findByIdOrNull(id)?.takeIf { !it.isDeleted() }?.toResponse()
    }

    override fun getCommentsByPostId(postId: Long): List<CommentResponse> {
        return commentRepository.findByPostIdAndDeletedAtIsNullOrderByCreatedAtAsc(postId).map { it.toResponse() }
    }

    override fun getReplies(parentCommentId: Long): List<CommentResponse> {
        return commentRepository.findByParentIdAndDeletedAtIsNull(parentCommentId).map { it.toResponse() }
    }

    @Transactional
    override fun createComment(postId: Long, authorId: Long, content: String, parentId: Long?): CommentResponse {
        val comment = Comment(
            postId = postId,
            authorId = authorId,
            content = content,
            parentId = parentId
        )
        val saved = commentRepository.save(comment)

        events.publishEvent(CommentCreatedEvent(
            commentId = saved.id!!,
            postId = saved.postId,
            authorId = saved.authorId
        ))

        return saved.toResponse()
    }

    @Transactional
    override fun updateComment(id: Long, content: String): CommentResponse? {
        val comment = commentRepository.findByIdOrNull(id)?.takeIf { !it.isDeleted() } ?: return null
        comment.content = content
        return commentRepository.save(comment).toResponse()
    }

    @Transactional
    override fun deleteComment(id: Long): Boolean {
        val comment = commentRepository.findByIdOrNull(id)?.takeIf { !it.isDeleted() } ?: return false
        comment.deletedAt = LocalDateTime.now()
        commentRepository.save(comment)
        return true
    }

    @Transactional
    override fun incrementLikes(id: Long): CommentResponse? {
        val comment = commentRepository.findByIdOrNull(id)?.takeIf { !it.isDeleted() } ?: return null
        comment.likes++
        return commentRepository.save(comment).toResponse()
    }
}
