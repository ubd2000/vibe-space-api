package com.vibe.space.creator.internal.service

import com.vibe.space.creator.api.CreatorService
import com.vibe.space.creator.api.PortfolioService
import com.vibe.space.creator.api.dto.CreatePortfolioItemRequest
import com.vibe.space.creator.api.dto.PortfolioItemResponse
import com.vibe.space.creator.api.dto.UpdatePortfolioItemRequest
import com.vibe.space.creator.api.dto.toResponse
import com.vibe.space.creator.internal.domain.PortfolioItem
import com.vibe.space.creator.internal.repository.PortfolioRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
@Transactional(readOnly = true)
internal class PortfolioServiceImpl(
    private val portfolioRepository: PortfolioRepository,
    private val creatorService: CreatorService
) : PortfolioService {

    override fun getCreatorPortfolio(creatorId: Long): List<PortfolioItemResponse> {
        return portfolioRepository.findByCreatorIdAndActiveTrueOrderByDisplayOrderAsc(creatorId)
            .map { it.toResponse() }
    }

    @Transactional
    override fun createPortfolioItem(request: CreatePortfolioItemRequest): PortfolioItemResponse {
        // 크리에이터 존재 확인
        creatorService.getCreatorById(request.creatorId)
            ?: throw IllegalArgumentException("Creator not found: ${request.creatorId}")

        val item = PortfolioItem(
            creatorId = request.creatorId,
            title = request.title,
            description = request.description,
            imageUrl = request.imageUrl,
            projectUrl = request.projectUrl,
            displayOrder = request.displayOrder
        )
        val saved = portfolioRepository.save(item)
        return saved.toResponse()
    }

    @Transactional
    override fun updatePortfolioItem(id: Long, request: UpdatePortfolioItemRequest): PortfolioItemResponse? {
        val item = portfolioRepository.findById(id).orElse(null) ?: return null

        request.title?.let { item.title = it }
        request.description?.let { item.description = it }
        request.imageUrl?.let { item.imageUrl = it }
        request.projectUrl?.let { item.projectUrl = it }
        request.displayOrder?.let { item.displayOrder = it }
        request.active?.let { item.active = it }

        val updated = portfolioRepository.save(item)
        return updated.toResponse()
    }

    @Transactional
    override fun deletePortfolioItem(id: Long): Boolean {
        val item = portfolioRepository.findById(id).orElse(null) ?: return false
        item.active = false
        portfolioRepository.save(item)
        return true
    }
}
