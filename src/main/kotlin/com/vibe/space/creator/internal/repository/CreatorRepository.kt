package com.vibe.space.creator.internal.repository

import com.vibe.space.creator.internal.domain.Creator
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository

@Repository
interface CreatorRepository : JpaRepository<Creator, Long> {

    fun findByUserId(userId: Long): Creator?

    fun findByVerifiedTrue(): List<Creator>

    fun findByActiveTrueOrderByStatsRatingDesc(): List<Creator>

    @Query("""
        SELECT c FROM Creator c
        WHERE c.active = true AND c.verified = true
        ORDER BY c.stats.followers DESC
    """)
    fun findTopCreatorsByFollowers(): List<Creator>

    @Query("""
        SELECT c FROM Creator c
        WHERE c.active = true
        AND c.stats.rating >= :minRating
        ORDER BY c.stats.rating DESC, c.stats.totalReviews DESC
    """)
    fun findByMinimumRating(minRating: Double): List<Creator>

    fun existsByUserId(userId: Long): Boolean
}
