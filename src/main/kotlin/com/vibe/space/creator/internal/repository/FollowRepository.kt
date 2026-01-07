package com.vibe.space.creator.internal.repository

import com.vibe.space.creator.internal.domain.Follow
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

@Repository
internal interface FollowRepository : JpaRepository<Follow, Long> {
    fun findByFollowerId(followerId: Long): List<Follow>
    fun findByCreatorId(creatorId: Long): List<Follow>
    fun findByFollowerIdAndCreatorId(followerId: Long, creatorId: Long): Follow?
    fun deleteByFollowerIdAndCreatorId(followerId: Long, creatorId: Long)
    fun existsByFollowerIdAndCreatorId(followerId: Long, creatorId: Long): Boolean
    fun countByCreatorId(creatorId: Long): Long
}
