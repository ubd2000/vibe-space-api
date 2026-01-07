package com.vibe.space.creator.api

import com.vibe.space.creator.api.dto.CreatePortfolioItemRequest
import com.vibe.space.creator.api.dto.PortfolioItemResponse
import com.vibe.space.creator.api.dto.UpdatePortfolioItemRequest

interface PortfolioService {
    fun getCreatorPortfolio(creatorId: Long): List<PortfolioItemResponse>
    fun createPortfolioItem(request: CreatePortfolioItemRequest): PortfolioItemResponse
    fun updatePortfolioItem(id: Long, request: UpdatePortfolioItemRequest): PortfolioItemResponse?
    fun deletePortfolioItem(id: Long): Boolean
}
