package com.vibe.space.creator.internal.service

import com.vibe.space.creator.api.CreatorService
import com.vibe.space.creator.api.dto.CreatorResponse
import com.vibe.space.creator.api.dto.toResponse
import com.vibe.space.creator.api.events.*
import com.vibe.space.creator.internal.domain.Creator
import com.vibe.space.creator.internal.repository.CreatorRepository
import org.springframework.context.ApplicationEventPublisher
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
@Transactional(readOnly = true)
internal class CreatorServiceImpl(
    private val creatorRepository: CreatorRepository,
    private val events: ApplicationEventPublisher
) : CreatorService {

    override fun getAllCreators(): List<CreatorResponse> {
        return creatorRepository.findAll().map { it.toResponse() }
    }

    override fun getVerifiedCreators(): List<CreatorResponse> {
        return creatorRepository.findByVerifiedTrue().map { it.toResponse() }
    }

    override fun getCreatorById(id: Long): CreatorResponse? {
        return creatorRepository.findById(id).orElse(null)?.toResponse()
    }

    override fun getCreatorByUserId(userId: Long): CreatorResponse? {
        return creatorRepository.findByUserId(userId)?.toResponse()
    }

    override fun getTopCreatorsByFollowers(): List<CreatorResponse> {
        return creatorRepository.findTopCreatorsByFollowers().map { it.toResponse() }
    }

    override fun getTopRatedCreators(): List<CreatorResponse> {
        return creatorRepository.findByActiveTrueOrderByStatsRatingDesc().map { it.toResponse() }
    }

    @Transactional
    override fun createCreator(
        userId: Long,
        displayName: String,
        description: String?,
        avatarUrl: String?
    ): CreatorResponse {
        // Check if creator already exists for this user
        if (creatorRepository.existsByUserId(userId)) {
            throw IllegalArgumentException("Creator already exists for user ID: $userId")
        }

        val creator = Creator(
            userId = userId,
            displayName = displayName,
            description = description,
            avatarUrl = avatarUrl
        )
        val savedCreator = creatorRepository.save(creator)

        // 이벤트 발행
        events.publishEvent(
            CreatorCreatedEvent(
                creatorId = savedCreator.id!!,
                userId = savedCreator.userId,
                displayName = savedCreator.displayName
            )
        )

        return savedCreator.toResponse()
    }

    @Transactional
    override fun updateCreator(
        id: Long,
        displayName: String?,
        description: String?,
        avatarUrl: String?
    ): CreatorResponse? {
        val creator = creatorRepository.findById(id).orElse(null) ?: return null

        displayName?.let { creator.displayName = it }
        description?.let { creator.description = it }
        avatarUrl?.let { creator.avatarUrl = it }

        return creatorRepository.save(creator).toResponse()
    }

    @Transactional
    override fun verifyCreator(id: Long): CreatorResponse? {
        val creator = creatorRepository.findById(id).orElse(null) ?: return null

        if (creator.verified) {
            return creator.toResponse() // Already verified
        }

        creator.verified = true
        creator.verifiedAt = java.time.LocalDateTime.now()
        val verifiedCreator = creatorRepository.save(creator)

        // 검증 이벤트 발행
        events.publishEvent(
            CreatorVerifiedEvent(
                creatorId = verifiedCreator.id!!,
                displayName = verifiedCreator.displayName
            )
        )

        return verifiedCreator.toResponse()
    }

    @Transactional
    override fun updateCreatorStats(
        id: Long,
        followersIncrement: Int,
        salesIncrement: Int
    ): CreatorResponse? {
        val creator = creatorRepository.findById(id).orElse(null) ?: return null

        creator.stats.followers += followersIncrement
        creator.stats.totalSales += salesIncrement

        val updatedCreator = creatorRepository.save(creator)

        // 통계 업데이트 이벤트 발행
        events.publishEvent(
            CreatorStatsUpdatedEvent(
                creatorId = updatedCreator.id!!,
                followers = updatedCreator.stats.followers,
                totalSales = updatedCreator.stats.totalSales,
                rating = updatedCreator.stats.rating
            )
        )

        return updatedCreator.toResponse()
    }

    @Transactional
    override fun recalculateCreatorRating(creatorId: Long, averageRating: Double, totalReviews: Int): CreatorResponse? {
        val creator = creatorRepository.findById(creatorId).orElse(null) ?: return null

        creator.stats.rating = averageRating
        creator.stats.totalReviews = totalReviews

        return creatorRepository.save(creator).toResponse()
    }

    @Transactional
    override fun deactivateCreator(id: Long): Boolean {
        val creator = creatorRepository.findById(id).orElse(null) ?: return false
        creator.active = false
        creatorRepository.save(creator)
        return true
    }

    override fun existsByUserId(userId: Long): Boolean {
        return creatorRepository.existsByUserId(userId)
    }

    @Transactional
    override fun recordSale(creatorId: Long, quantity: Int): CreatorResponse? {
        val creator = creatorRepository.findById(creatorId).orElse(null) ?: return null

        // 판매량 증가
        creator.stats.totalSales += quantity

        val updatedCreator = creatorRepository.save(creator)

        // 통계 업데이트 이벤트 발행
        events.publishEvent(
            CreatorStatsUpdatedEvent(
                creatorId = updatedCreator.id!!,
                followers = updatedCreator.stats.followers,
                totalSales = updatedCreator.stats.totalSales,
                rating = updatedCreator.stats.rating
            )
        )

        return updatedCreator.toResponse()
    }
}
