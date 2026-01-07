package com.vibe.space.creator.internal.repository

import com.vibe.space.creator.internal.domain.PortfolioItem
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

@Repository
internal interface PortfolioRepository : JpaRepository<PortfolioItem, Long> {
    fun findByCreatorIdAndActiveTrueOrderByDisplayOrderAsc(creatorId: Long): List<PortfolioItem>
    fun findByCreatorId(creatorId: Long): List<PortfolioItem>
}
