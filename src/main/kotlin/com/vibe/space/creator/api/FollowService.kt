package com.vibe.space.creator.api

import com.vibe.space.creator.api.dto.FollowResponse

interface FollowService {
    fun follow(followerId: Long, creatorId: Long): FollowResponse
    fun unfollow(followerId: Long, creatorId: Long): Boolean
    fun getFollowing(followerId: Long): List<FollowResponse>
    fun getFollowers(creatorId: Long): List<FollowResponse>
    fun isFollowing(followerId: Long, creatorId: Long): Boolean
    fun getFollowerCount(creatorId: Long): Long
}
