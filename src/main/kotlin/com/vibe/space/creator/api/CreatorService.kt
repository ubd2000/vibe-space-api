package com.vibe.space.creator.api

import com.vibe.space.creator.api.dto.CreatorResponse

/**
 * Creator 모듈의 공개 API 인터페이스
 */
interface CreatorService {

    fun getAllCreators(): List<CreatorResponse>

    fun getVerifiedCreators(): List<CreatorResponse>

    fun getCreatorById(id: Long): CreatorResponse?

    fun getCreatorByUserId(userId: Long): CreatorResponse?

    fun getTopCreatorsByFollowers(): List<CreatorResponse>

    fun getTopRatedCreators(): List<CreatorResponse>

    fun createCreator(
        userId: Long,
        displayName: String,
        description: String? = null,
        avatarUrl: String? = null
    ): CreatorResponse

    fun updateCreator(
        id: Long,
        displayName: String? = null,
        description: String? = null,
        avatarUrl: String? = null
    ): CreatorResponse?

    fun verifyCreator(id: Long): CreatorResponse?

    fun updateCreatorStats(
        id: Long,
        followersIncrement: Int = 0,
        salesIncrement: Int = 0
    ): CreatorResponse?

    fun recalculateCreatorRating(creatorId: Long, averageRating: Double, totalReviews: Int): CreatorResponse?

    fun deactivateCreator(id: Long): Boolean

    fun existsByUserId(userId: Long): Boolean

    fun recordSale(creatorId: Long, quantity: Int): CreatorResponse?
}
