package com.vibe.space.community.web

import com.vibe.space.community.api.PostService
import com.vibe.space.community.api.dto.*
import io.swagger.v3.oas.annotations.tags.Tag
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@Tag(name = "Post", description = "게시글 관리 API")
@RestController
@RequestMapping("/api/posts")
class PostController(
    private val postService: PostService
) {

    @GetMapping
    fun getAllPosts(): ResponseEntity<List<PostResponse>> {
        val posts = postService.getActivePosts()
        return ResponseEntity.ok(posts)
    }

    @GetMapping("/{postId}")
    fun getPost(@PathVariable postId: Long): ResponseEntity<PostResponse> {
        val post = postService.getPostById(postId)
            ?: return ResponseEntity.notFound().build()
        return ResponseEntity.ok(post)
    }

    @GetMapping("/author/{authorId}")
    fun getPostsByAuthor(@PathVariable authorId: Long): ResponseEntity<List<PostResponse>> {
        val posts = postService.getPostsByAuthorId(authorId)
        return ResponseEntity.ok(posts)
    }

    @GetMapping("/category/{category}")
    fun getPostsByCategory(@PathVariable category: String): ResponseEntity<List<PostResponse>> {
        val posts = postService.getPostsByCategory(category)
        return ResponseEntity.ok(posts)
    }

    @GetMapping("/pinned")
    fun getPinnedPosts(): ResponseEntity<List<PostResponse>> {
        val posts = postService.getPinnedPosts()
        return ResponseEntity.ok(posts)
    }

    @PostMapping
    fun createPost(@RequestBody request: CreatePostRequest): ResponseEntity<PostResponse> {
        val post = postService.createPost(
            authorId = request.authorId,
            title = request.title,
            content = request.content,
            category = request.category,
            imageUrl = request.imageUrl
        )
        return ResponseEntity.status(HttpStatus.CREATED).body(post)
    }

    @PatchMapping("/{postId}")
    fun updatePost(
        @PathVariable postId: Long,
        @RequestBody request: UpdatePostRequest
    ): ResponseEntity<PostResponse> {
        val post = postService.updatePost(
            id = postId,
            title = request.title,
            content = request.content,
            category = request.category,
            imageUrl = request.imageUrl
        ) ?: return ResponseEntity.notFound().build()
        return ResponseEntity.ok(post)
    }

    @PostMapping("/{postId}/view")
    fun incrementViews(@PathVariable postId: Long): ResponseEntity<Void> {
        postService.incrementViews(postId)
        return ResponseEntity.ok().build()
    }

    @PostMapping("/{postId}/like")
    fun incrementLikes(@PathVariable postId: Long): ResponseEntity<PostResponse> {
        val post = postService.incrementLikes(postId)
            ?: return ResponseEntity.notFound().build()
        return ResponseEntity.ok(post)
    }

    @PostMapping("/{postId}/pin")
    fun pinPost(@PathVariable postId: Long): ResponseEntity<PostResponse> {
        val post = postService.pinPost(postId)
            ?: return ResponseEntity.notFound().build()
        return ResponseEntity.ok(post)
    }

    @PostMapping("/{postId}/unpin")
    fun unpinPost(@PathVariable postId: Long): ResponseEntity<PostResponse> {
        val post = postService.unpinPost(postId)
            ?: return ResponseEntity.notFound().build()
        return ResponseEntity.ok(post)
    }

    @DeleteMapping("/{postId}")
    fun deactivatePost(@PathVariable postId: Long): ResponseEntity<Void> {
        val deactivated = postService.deactivatePost(postId)
        return if (deactivated) {
            ResponseEntity.noContent().build()
        } else {
            ResponseEntity.notFound().build()
        }
    }
}
