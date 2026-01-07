package com.vibe.space.creator.internal.service

import com.vibe.space.creator.api.CreatorService
import com.vibe.space.creator.api.FollowService
import com.vibe.space.creator.api.dto.FollowResponse
import com.vibe.space.creator.api.dto.toResponse
import com.vibe.space.creator.api.events.CreatorFollowedEvent
import com.vibe.space.creator.api.events.CreatorUnfollowedEvent
import com.vibe.space.creator.internal.domain.Follow
import com.vibe.space.creator.internal.repository.FollowRepository
import org.springframework.context.ApplicationEventPublisher
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
@Transactional(readOnly = true)
internal class FollowServiceImpl(
    private val followRepository: FollowRepository,
    private val creatorService: CreatorService,
    private val events: ApplicationEventPublisher
) : FollowService {

    @Transactional
    override fun follow(followerId: Long, creatorId: Long): FollowResponse {
        // 크리에이터 존재 확인
        creatorService.getCreatorById(creatorId)
            ?: throw IllegalArgumentException("Creator not found: $creatorId")

        // 이미 팔로우 중인지 확인
        val existing = followRepository.findByFollowerIdAndCreatorId(followerId, creatorId)
        if (existing != null) {
            return existing.toResponse()
        }

        val follow = Follow(
            followerId = followerId,
            creatorId = creatorId
        )
        val saved = followRepository.save(follow)

        // 크리에이터 팔로워 수 증가
        creatorService.updateCreatorStats(creatorId, followersIncrement = 1)

        events.publishEvent(
            CreatorFollowedEvent(
                followerId = followerId,
                creatorId = creatorId
            )
        )

        return saved.toResponse()
    }

    @Transactional
    override fun unfollow(followerId: Long, creatorId: Long): Boolean {
        val follow = followRepository.findByFollowerIdAndCreatorId(followerId, creatorId) ?: return false
        followRepository.delete(follow)

        // 크리에이터 팔로워 수 감소
        creatorService.updateCreatorStats(creatorId, followersIncrement = -1)

        events.publishEvent(
            CreatorUnfollowedEvent(
                followerId = followerId,
                creatorId = creatorId
            )
        )

        return true
    }

    override fun getFollowing(followerId: Long): List<FollowResponse> {
        return followRepository.findByFollowerId(followerId).map { it.toResponse() }
    }

    override fun getFollowers(creatorId: Long): List<FollowResponse> {
        return followRepository.findByCreatorId(creatorId).map { it.toResponse() }
    }

    override fun isFollowing(followerId: Long, creatorId: Long): Boolean {
        return followRepository.existsByFollowerIdAndCreatorId(followerId, creatorId)
    }

    override fun getFollowerCount(creatorId: Long): Long {
        return followRepository.countByCreatorId(creatorId)
    }
}
