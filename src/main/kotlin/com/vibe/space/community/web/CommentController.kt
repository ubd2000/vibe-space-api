package com.vibe.space.community.web

import com.vibe.space.community.api.CommentService
import com.vibe.space.community.api.dto.CommentResponse
import com.vibe.space.community.api.dto.CreateCommentRequest
import com.vibe.space.community.api.dto.UpdateCommentRequest
import io.swagger.v3.oas.annotations.tags.Tag
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@Tag(name = "Comment", description = "댓글 관리 API")
@RestController
@RequestMapping("/api/comments")
class CommentController(
    private val commentService: CommentService
) {

    @GetMapping
    fun getAllComments(): ResponseEntity<List<CommentResponse>> {
        val comments = commentService.getAllComments()
        return ResponseEntity.ok(comments)
    }

    @GetMapping("/{commentId}")
    fun getComment(@PathVariable commentId: Long): ResponseEntity<CommentResponse> {
        val comment = commentService.getCommentById(commentId)
            ?: return ResponseEntity.notFound().build()
        return ResponseEntity.ok(comment)
    }

    @GetMapping("/post/{postId}")
    fun getCommentsByPost(@PathVariable postId: Long): ResponseEntity<List<CommentResponse>> {
        val comments = commentService.getCommentsByPostId(postId)
        return ResponseEntity.ok(comments)
    }

    @GetMapping("/{commentId}/replies")
    fun getReplies(@PathVariable commentId: Long): ResponseEntity<List<CommentResponse>> {
        val replies = commentService.getReplies(commentId)
        return ResponseEntity.ok(replies)
    }

    @PostMapping
    fun createComment(@RequestBody request: CreateCommentRequest): ResponseEntity<CommentResponse> {
        val comment = commentService.createComment(
            postId = request.postId,
            authorId = request.authorId,
            content = request.content,
            parentId = request.parentId
        )
        return ResponseEntity.status(HttpStatus.CREATED).body(comment)
    }

    @PatchMapping("/{commentId}")
    fun updateComment(
        @PathVariable commentId: Long,
        @RequestBody request: UpdateCommentRequest
    ): ResponseEntity<CommentResponse> {
        val comment = commentService.updateComment(commentId, request.content)
            ?: return ResponseEntity.notFound().build()
        return ResponseEntity.ok(comment)
    }

    @DeleteMapping("/{commentId}")
    fun deleteComment(@PathVariable commentId: Long): ResponseEntity<Void> {
        val deleted = commentService.deleteComment(commentId)
        return if (deleted) {
            ResponseEntity.noContent().build()
        } else {
            ResponseEntity.notFound().build()
        }
    }

    @PostMapping("/{commentId}/like")
    fun incrementLikes(@PathVariable commentId: Long): ResponseEntity<CommentResponse> {
        val comment = commentService.incrementLikes(commentId)
            ?: return ResponseEntity.notFound().build()
        return ResponseEntity.ok(comment)
    }
}
