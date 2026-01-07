package com.vibe.space.creator.web

import com.vibe.space.creator.api.FollowService
import com.vibe.space.creator.api.dto.FollowRequest
import com.vibe.space.creator.api.dto.FollowResponse
import io.swagger.v3.oas.annotations.tags.Tag
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@Tag(name = "Follow", description = "팔로우 API")
@RestController
@RequestMapping("/api/follows")
class FollowController(
    private val followService: FollowService
) {

    @PostMapping
    fun follow(@RequestBody request: FollowRequest): ResponseEntity<FollowResponse> {
        val follow = followService.follow(request.followerId, request.creatorId)
        return ResponseEntity.status(HttpStatus.CREATED).body(follow)
    }

    @DeleteMapping("/follower/{followerId}/creator/{creatorId}")
    fun unfollow(
        @PathVariable followerId: Long,
        @PathVariable creatorId: Long
    ): ResponseEntity<Void> {
        val unfollowed = followService.unfollow(followerId, creatorId)
        return if (unfollowed) ResponseEntity.noContent().build()
        else ResponseEntity.notFound().build()
    }

    @GetMapping("/user/{userId}")
    fun getFollowing(@PathVariable userId: Long): ResponseEntity<List<FollowResponse>> {
        val following = followService.getFollowing(userId)
        return ResponseEntity.ok(following)
    }

    @GetMapping("/creator/{creatorId}/followers")
    fun getFollowers(@PathVariable creatorId: Long): ResponseEntity<List<FollowResponse>> {
        val followers = followService.getFollowers(creatorId)
        return ResponseEntity.ok(followers)
    }

    @GetMapping("/follower/{followerId}/creator/{creatorId}/exists")
    fun isFollowing(
        @PathVariable followerId: Long,
        @PathVariable creatorId: Long
    ): ResponseEntity<Boolean> {
        val isFollowing = followService.isFollowing(followerId, creatorId)
        return ResponseEntity.ok(isFollowing)
    }
}
